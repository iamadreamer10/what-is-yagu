package com.whatisyagu.content;

import com.whatisyagu.content.ContentSet.QuizChoiceRow;
import com.whatisyagu.content.ContentSet.QuizQuestionRow;
import com.whatisyagu.content.ContentSet.QuizScoreRow;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.Mark;
import org.yaml.snakeyaml.error.MarkedYAMLException;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.reader.StreamReader;

/**
 * 응원팀 알맹이 파일(quiz.yaml)을 읽고 검사한다 (F2 명세 6.6, D-136). DB는 건드리지 않는다.
 * 틀린 곳은 받은 목록에 모두 더한다 (AC-F2-11). 하나라도 더했으면 돌려준 값은 쓰지 않는다.
 */
final class QuizParser {

    /** 프로그램이 질문마다 맨 끝에 붙이는 선택지. 어느 팀에도 점수를 주지 않는다. */
    static final String NO_PREFERENCE = "상관없어요";

    private static final int QUESTION_MAX = 100;
    private static final int CHOICE_MAX = 50;
    private static final int REASON_MAX = 100;

    private final String fileName;
    private final Set<String> teamNames;
    private final List<String> problems;

    private QuizParser(String fileName, Set<String> teamNames, List<String> problems) {
        this.fileName = fileName;
        this.teamNames = teamNames;
        this.problems = problems;
    }

    static List<QuizQuestionRow> parse(Path file, Set<String> teamNames, List<String> problems) {
        QuizParser parser = new QuizParser(file.getFileName().toString(), teamNames, problems);
        String yaml = parser.read(file);
        if (yaml == null) {
            return List.of();
        }
        Object root;
        try {
            root = load(yaml);
        } catch (YAMLException e) {
            problems.add(parser.fileName + lineOf(e) + ": YAML로 읽을 수 없다 (" + reasonOf(e) + ")");
            return List.of();
        }
        return parser.parseQuestions(root);
    }

    // ---- 파일 읽기 ----

    private String read(Path file) {
        String text;
        try {
            text = Files.readString(file, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            problems.add(fileName + ": UTF-8 글자가 아닌 곳이 있다. UTF-8로 저장한다");
            return null;
        } catch (IOException e) {
            problems.add(fileName + " 을(를) 읽을 수 없다: " + e.getMessage());
            return null;
        }
        // YAML에 쓸 수 없는 제어 문자. snakeyaml 오류에는 줄 번호가 없어 먼저 찾는다
        int line = 1;
        for (int i = 0; i < text.length(); i += Character.charCount(text.codePointAt(i))) {
            int c = text.codePointAt(i);
            if (c == '\n') {
                line++;
            } else if (!StreamReader.isPrintable(c)) {
                problems.add(fileName + " " + line + "번째 줄: YAML로 읽을 수 없다 (쓸 수 없는 글자 U+"
                        + String.format("%04X", c) + ")");
                return null;
            }
        }
        return text;
    }

    /** SafeConstructor 는 글·숫자·목록·표만 만든다. 파일이 자바 객체를 만들게 두지 않는다. */
    private static Object load(String yaml) {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false); // 같은 칸을 두 번 적으면 앞의 것이 조용히 사라진다
        return new Yaml(new SafeConstructor(options)).load(yaml);
    }

    private static String lineOf(YAMLException e) {
        if (e instanceof MarkedYAMLException marked) {
            Mark mark = marked.getProblemMark() != null ? marked.getProblemMark() : marked.getContextMark();
            if (mark != null) {
                return " " + (mark.getLine() + 1) + "번째 줄";
            }
        }
        return "";
    }

    private static String reasonOf(YAMLException e) {
        return e instanceof MarkedYAMLException marked && marked.getProblem() != null
                ? marked.getProblem() : e.getMessage();
    }

    // ---- 검사 ----

    private List<QuizQuestionRow> parseQuestions(Object root) {
        Map<?, ?> top = map(root, Set.of("questions"), fileName);
        if (top == null) {
            return List.of();
        }
        List<QuizQuestionRow> result = new ArrayList<>();
        int colorNo = 0;
        int no = 0;
        for (Object item : list(top, "questions", "질문이", fileName)) {
            no++;
            String where = fileName + " 질문 " + no;
            Map<?, ?> question = map(item, Set.of("text", "color", "choices"), where);
            if (question == null) {
                continue;
            }
            String text = text(question.get("text"), "text", QUESTION_MAX, where);
            boolean color = color(question, where);
            if (color && colorNo > 0) {
                problems.add(where + ": 색 질문은 하나만 둔다 (질문 " + colorNo + "도 색 질문이다)");
            } else if (color) {
                colorNo = no;
            }
            result.add(new QuizQuestionRow(text, color, parseChoices(question, where)));
        }
        return result;
    }

    private List<QuizChoiceRow> parseChoices(Map<?, ?> question, String questionWhere) {
        List<QuizChoiceRow> result = new ArrayList<>();
        int no = 0;
        for (Object item : list(question, "choices", "선택지가", questionWhere)) {
            no++;
            String where = questionWhere + " > 선택지 " + no;
            Map<?, ?> choice = map(item, Set.of("text", "teams"), where);
            if (choice == null) {
                continue;
            }
            String text = text(choice.get("text"), "text", CHOICE_MAX, where);
            if (text != null && text.replaceAll("\\s", "").equals(NO_PREFERENCE)) {
                problems.add(where + ": \"" + NO_PREFERENCE + "\"는 적지 않는다. 프로그램이 맨 끝에 붙인다");
                continue;
            }
            result.add(new QuizChoiceRow(text, parseScores(choice, where)));
        }
        result.add(new QuizChoiceRow(NO_PREFERENCE, List.of()));
        return result;
    }

    private List<QuizScoreRow> parseScores(Map<?, ?> choice, String choiceWhere) {
        List<QuizScoreRow> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int no = 0;
        for (Object item : list(choice, "teams", "어울리는 팀이", choiceWhere)) {
            no++;
            String where = choiceWhere + " > 팀 " + no;
            Map<?, ?> row = map(item, Set.of("team", "score", "reasons"), where);
            if (row == null) {
                continue;
            }
            String team = text(row.get("team"), "team", Integer.MAX_VALUE, where);
            if (team != null && !teamNames.contains(team)) {
                problems.add(where + ": 없는 팀 이름이다 (" + team + ")");
            } else if (team != null && !seen.add(team)) {
                problems.add(where + ": " + team + " 이(가) 한 선택지에 두 번 나온다");
            }
            int score = score(row.get("score"), where);
            List<String> reasons = new ArrayList<>();
            int reasonNo = 0;
            for (Object reason : list(row, "reasons", "이유 문장이", where)) {
                reasonNo++;
                reasons.add(text(reason, "이유 " + reasonNo, REASON_MAX, where));
            }
            result.add(new QuizScoreRow(team, score, reasons));
        }
        return result;
    }

    // ---- 도우미 ----

    /** 칸 이름이 있는 묶음인지 보고, 모르는 칸을 알린다. */
    private Map<?, ?> map(Object value, Set<String> keys, String where) {
        if (!(value instanceof Map<?, ?> map)) {
            problems.add(where + ": " + String.join(", ", keys.stream().sorted().toList()) + " 칸이 있어야 한다");
            return null;
        }
        map.keySet().stream().filter(k -> !(k instanceof String s && keys.contains(s)))
                .forEach(k -> problems.add(where + ": 모르는 칸이다 (" + k + ")"));
        return map;
    }

    /** 1개 이상인 목록. */
    private List<?> list(Map<?, ?> map, String key, String name, String where) {
        Object value = map.get(key);
        if (value != null && !(value instanceof List<?>)) {
            problems.add(where + ": " + key + " 은(는) 목록이어야 한다");
            return List.of();
        }
        if (value == null || ((List<?>) value).isEmpty()) {
            problems.add(where + ": " + name + " 없다 (" + key + ", 1개 이상)");
            return List.of();
        }
        return (List<?>) value;
    }

    private String text(Object value, String name, int max, String where) {
        if (value == null || value instanceof String s && s.isBlank()) {
            problems.add(where + ": " + name + " 이(가) 비었다");
            return null;
        }
        if (!(value instanceof String s)) {
            problems.add(where + ": " + name + " 이(가) 글이 아니다 (" + value + "). 따옴표로 감싼다");
            return null;
        }
        String text = s.strip();
        if (text.length() > max) {
            problems.add(where + ": " + name + " 은(는) " + max + "자까지다 (지금 " + text.length() + "자)");
        }
        return text;
    }

    private int score(Object value, String where) {
        if (value == null) {
            problems.add(where + ": score 이(가) 비었다");
        } else if (!(value instanceof Integer score) || score < 1) {
            problems.add(where + ": score 은(는) 1 이상의 정수다 (" + value + ")");
        } else {
            return score;
        }
        return 0;
    }

    private boolean color(Map<?, ?> question, String where) {
        if (!question.containsKey("color")) {
            return false;
        }
        if (question.get("color") instanceof Boolean color) {
            return color;
        }
        problems.add(where + ": color 는 true 만 쓴다. 색 질문이 아니면 적지 않는다 (" + question.get("color") + ")");
        return false;
    }
}
