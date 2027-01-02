package com.whatisyagu.quiz;

import java.util.List;

/** `GET /api/team-quiz` 응답 (api.yaml TeamQuizResponse). 점수, 이유, 색 질문인지는 담지 않는다 (AC-F2-01). */
record TeamQuizResponse(List<Question> questions) {

    record Question(int questionNo, String text, List<Choice> choices) {
    }

    record Choice(int choiceNo, String text) {
    }

    static TeamQuizResponse of(Quiz quiz) {
        return new TeamQuizResponse(quiz.questions().stream()
                .map(q -> new Question(q.no(), q.text(),
                        q.choices().stream().map(c -> new Choice(c.no(), c.text())).toList()))
                .toList());
    }
}
