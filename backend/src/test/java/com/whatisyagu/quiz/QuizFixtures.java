package com.whatisyagu.quiz;

import com.whatisyagu.quiz.Quiz.Choice;
import com.whatisyagu.quiz.Quiz.Picked;
import com.whatisyagu.quiz.Quiz.Question;
import com.whatisyagu.quiz.Quiz.TeamScore;
import java.util.List;

/** L1 테스트에서 고른 답을 만드는 도우미. 팀은 t0~t9, teams.csv 의 0번~9번 자리를 뜻한다. */
final class QuizFixtures {

    static final List<String> TEAMS = List.of("t0", "t1", "t2", "t3", "t4", "t5", "t6", "t7", "t8", "t9");

    private QuizFixtures() {
    }

    static TeamScore score(String team, int score, String... reasons) {
        return new TeamScore(team, score, reasons.length == 0 ? List.of("(임시) 이유") : List.of(reasons));
    }

    /** 색 질문이 아닌 질문에서 고른 답. */
    static Picked answer(int questionNo, int choiceNo, TeamScore... scores) {
        return picked(questionNo, false, choiceNo, scores);
    }

    static Picked colorAnswer(int questionNo, int choiceNo, TeamScore... scores) {
        return picked(questionNo, true, choiceNo, scores);
    }

    static Picked noPreference(int questionNo, int choiceNo) {
        return picked(questionNo, false, choiceNo);
    }

    private static Picked picked(int questionNo, boolean color, int choiceNo, TeamScore... scores) {
        Choice choice = new Choice(choiceNo, "(임시) 선택지", List.of(scores));
        return new Picked(new Question(questionNo, "(임시) 질문", color, List.of(choice)), choice);
    }
}
