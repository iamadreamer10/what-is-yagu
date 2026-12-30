package com.whatisyagu.quiz;

import com.whatisyagu.common.ApiException;
import com.whatisyagu.quiz.TeamQuizResultRequest.Answer;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 계산에 쓰는 질문지. DB와 상관없는 값만 담는다. 목록은 모두 번호 순서다.
 * 점수와 이유가 들어 있으므로 그대로 API로 내보내지 않는다 (AC-F2-01, 09).
 */
record Quiz(List<Question> questions) {

    /** color 는 색 질문인지다. 알맹이에 많아야 하나 있다 (F2 명세 6.1). */
    record Question(int no, String text, boolean color, List<Choice> choices) {
    }

    /** 질문마다 마지막 선택지는 "상관없어요"이고 scores 가 비어 있다. */
    record Choice(int no, String text, List<TeamScore> scores) {
    }

    /** team 은 팀 코드. 줄이 없는 팀은 0점이다. */
    record TeamScore(String team, int score, List<String> reasons) {
    }

    /** 질문 하나와 거기서 고른 선택지. */
    record Picked(Question question, Choice choice) {

        /** 이 답에서 그 팀이 받은 점수. 못 받았으면 null. */
        TeamScore scoreOf(String team) {
            return choice.scores().stream().filter(s -> s.team().equals(team)).findFirst().orElse(null);
        }
    }

    /**
     * 보낸 답을 질문 순서대로 맞춘다. 순서는 상관없다.
     * 질문마다 있는 선택지 하나씩이 아니면 400이다 (AC-F2-10).
     */
    List<Picked> pick(List<Answer> answers) {
        // 수가 같고 모든 질문에 답이 있으면 빠진 답, 겹친 답, 없는 질문이 없다
        if (answers == null || answers.size() != questions.size()
                || answers.stream().anyMatch(a -> a == null || a.questionNo() == null || a.choiceNo() == null)) {
            throw ApiException.badRequest();
        }
        Map<Integer, List<Answer>> byQuestion = answers.stream().collect(Collectors.groupingBy(Answer::questionNo));
        return questions.stream().map(pickIn(byQuestion)).toList();
    }

    private static Function<Question, Picked> pickIn(Map<Integer, List<Answer>> byQuestion) {
        return question -> {
            List<Answer> found = byQuestion.getOrDefault(question.no(), List.of());
            if (found.size() != 1) {
                throw ApiException.badRequest();
            }
            return question.choices().stream()
                    .filter(c -> c.no() == found.getFirst().choiceNo())
                    .findFirst()
                    .map(c -> new Picked(question, c))
                    .orElseThrow(ApiException::badRequest);
        };
    }
}
