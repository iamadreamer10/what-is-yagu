package com.whatisyagu.quiz;

import com.whatisyagu.content.ContentFormatException;
import com.whatisyagu.content.QuizFile;
import com.whatisyagu.quiz.Quiz.Choice;
import com.whatisyagu.quiz.Quiz.Picked;
import com.whatisyagu.quiz.Quiz.Question;
import com.whatisyagu.quiz.Quiz.TeamScore;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 쏠림 검사 (F2 명세 6.4). 서비스의 TeamRanking·ReasonWriter 를 그대로 불러 규칙을 두 벌로 두지 않는다.
 * 사람이 tools/quiz-balance.py 로 돌린다. 배포본에는 들어가지 않는다. 알려 주기만 하고 판정하지 않는다.
 */
final class QuizBalance {

    /** 답의 가짓수가 이보다 많으면 일부만 뽑는다. */
    static final int MAX_ALL = 1_000_000;
    static final int SAMPLE = 200_000;
    private static final String TEMPORARY = "(임시)";

    private QuizBalance() {
    }

    /**
     * @param possible 가능한 답의 가짓수
     * @param checked 계산한 답의 수. possible 보다 작으면 뽑은 것이다
     * @param first 팀마다 1위로 나온 답의 수. 없으면 0번이다
     * @param shown 팀마다 결과(1~3팀)에 나온 답의 수
     * @param noTeam 팀이 하나도 나오지 않은 답의 수
     * @param cards 나온 팀을 모두 센 수
     * @param fallbackCards 그중 "고른 답과 잘 맞는 팀이에요"가 나온 수
     * @param fallbackAnswers 그 문장이 하나라도 나온 답의 수
     */
    record Result(BigInteger possible, long checked, Map<String, Long> first, Map<String, Long> shown, long noTeam,
            long cards, long fallbackCards, long fallbackAnswers) {

        boolean sampled() {
            return possible.compareTo(BigInteger.valueOf(checked)) != 0;
        }
    }

    static Result analyze(Quiz quiz, List<String> teamOrder, int maxAll, int sample) {
        List<Question> questions = quiz.questions();
        BigInteger possible = questions.stream().map(q -> BigInteger.valueOf(q.choices().size()))
                .reduce(BigInteger.ONE, BigInteger::multiply);
        boolean all = possible.compareTo(BigInteger.valueOf(maxAll)) <= 0;
        long count = all ? possible.longValueExact() : sample;
        Random random = new Random(112); // 씨앗을 고정해 같은 파일이면 같은 숫자가 나온다
        ReasonWriter writer = new ReasonWriter(List::getFirst); // 어느 문장인지는 비율과 상관없다

        Map<String, Long> first = new HashMap<>();
        Map<String, Long> shown = new HashMap<>();
        long noTeam = 0;
        long cards = 0;
        long fallbackCards = 0;
        long fallbackAnswers = 0;
        for (long n = 0; n < count; n++) {
            List<Picked> picked = new ArrayList<>();
            long rest = n;
            for (Question q : questions) {
                int size = q.choices().size();
                picked.add(new Picked(q, q.choices().get(all ? (int) (rest % size) : random.nextInt(size))));
                rest /= size;
            }
            List<String> teams = TeamRanking.rank(picked, teamOrder);
            if (teams.isEmpty()) {
                noTeam++;
                continue;
            }
            first.merge(teams.getFirst(), 1L, Long::sum);
            teams.forEach(t -> shown.merge(t, 1L, Long::sum));
            long fallback = writer.write(picked, teams).stream().filter(ReasonWriter.FALLBACK::equals).count();
            cards += teams.size();
            fallbackCards += fallback;
            fallbackAnswers += fallback > 0 ? 1 : 0;
        }
        return new Result(possible, count, first, shown, noTeam, cards, fallbackCards, fallbackAnswers);
    }

    /** "(임시)"가 남은 곳. "임시 구장" 같은 말은 잡지 않으려고 괄호까지 본다. */
    static List<String> temporaryTexts(Quiz quiz) {
        List<String> found = new ArrayList<>();
        for (Question q : quiz.questions()) {
            String where = "질문 " + q.no();
            if (q.text().contains(TEMPORARY)) {
                found.add(where + ": " + q.text());
            }
            for (Choice c : q.choices()) {
                String choiceWhere = where + " > 선택지 " + c.no();
                if (c.text().contains(TEMPORARY)) {
                    found.add(choiceWhere + ": " + c.text());
                }
                for (TeamScore s : c.scores()) {
                    s.reasons().stream().filter(r -> r.contains(TEMPORARY))
                            .forEach(r -> found.add(choiceWhere + " > " + s.team() + " 이유: " + r));
                }
            }
        }
        return found;
    }

    static String report(Quiz quiz, List<String> teamOrder, Result r) {
        List<String> lines = new ArrayList<>();
        lines.add("# 응원팀 쏠림 검사");
        lines.add("");
        lines.add(r.sampled()
                ? "가능한 답 %,d가지가 너무 많아 %,d개를 뽑아 계산했다. 아래 비율은 어림값이다.".formatted(r.possible(), r.checked())
                : "가능한 답 %,d가지를 모두 계산했다.".formatted(r.possible()));
        lines.add("답을 고르게 고른다고 본 값이라 실제 사용자와는 다르다.");
        lines.add("");
        lines.add("| 팀 | 1위로 나온 비율 | 결과에 나온 비율 |");
        lines.add("| --- | --- | --- |");
        for (String team : teamOrder) {
            lines.add("| %s | %s | %s |".formatted(team, percent(r.first().getOrDefault(team, 0L), r.checked()),
                    percent(r.shown().getOrDefault(team, 0L), r.checked())));
        }
        lines.add("");
        List<String> neverFirst = teamOrder.stream().filter(t -> !r.first().containsKey(t)).toList();
        lines.add("- 한 번도 1위가 되지 않은 팀: " + (neverFirst.isEmpty() ? "없음" : String.join(", ", neverFirst))
                + (r.sampled() && !neverFirst.isEmpty() ? " (뽑은 답 안에서)" : ""));
        lines.add("- 팀이 나오지 않은 답 (모두 \"상관없어요\"): " + percent(r.noTeam(), r.checked()));
        lines.add("- \"" + ReasonWriter.FALLBACK + "\": 나온 팀의 " + percent(r.fallbackCards(), r.cards())
                + ", 하나라도 나온 답은 " + percent(r.fallbackAnswers(), r.checked()));
        List<String> temporary = temporaryTexts(quiz);
        lines.add("- 임시 글이 남은 곳: " + (temporary.isEmpty() ? "없음" : temporary.size() + "곳"));
        temporary.forEach(t -> lines.add("  - " + t));
        return String.join("\n", lines) + "\n";
    }

    static String percent(long part, long whole) {
        if (part > 0 && part * 1000 < whole) {
            return "0.1% 미만"; // 드물게 나오는 것과 전혀 없는 것을 가른다
        }
        return whole == 0 ? "0.0%" : "%.1f%%".formatted(100.0 * part / whole);
    }

    static Quiz toQuiz(QuizFile file) {
        List<Question> questions = new ArrayList<>();
        for (QuizFile.Question q : file.questions()) {
            List<Choice> choices = new ArrayList<>();
            for (QuizFile.Choice c : q.choices()) {
                choices.add(new Choice(choices.size() + 1, c.text(), c.scores().stream()
                        .map(s -> new TeamScore(s.team(), s.score(), s.reasons())).toList()));
            }
            questions.add(new Question(questions.size() + 1, q.text(), q.color(), choices));
        }
        return new Quiz(questions);
    }

    /** 인자: content 폴더, 결과를 쓸 파일. 콘솔 글자 깨짐을 피하려고 UTF-8 파일로 넘긴다. */
    public static void main(String[] args) throws IOException {
        String text;
        try {
            QuizFile file = QuizFile.read(Path.of(args[0]));
            Quiz quiz = toQuiz(file);
            text = report(quiz, file.teamOrder(), analyze(quiz, file.teamOrder(), MAX_ALL, SAMPLE));
        } catch (ContentFormatException e) {
            text = "오류: 콘텐츠를 읽을 수 없다. 아래를 고치고 다시 돌린다\n- " + String.join("\n- ", e.problems()) + "\n";
        }
        Files.writeString(Path.of(args[1]), text);
    }
}
