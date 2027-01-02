package com.whatisyagu.quiz;

import static com.whatisyagu.quiz.QuizFixtures.TEAMS;
import static com.whatisyagu.quiz.QuizFixtures.score;
import static org.assertj.core.api.Assertions.assertThat;

import com.whatisyagu.quiz.Quiz.Choice;
import com.whatisyagu.quiz.Quiz.Picked;
import com.whatisyagu.quiz.Quiz.Question;
import com.whatisyagu.quiz.TeamQuizResultRequest.Answer;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** L1 단위: 질문 수와 선택지 수가 다른 견본으로 질문부터 결과까지 (F2 명세 6.5, AC-F2-16). DB 없음. */
@Tag("F2")
class QuizTest {

    /** 질문 3개, 선택지 3·2·2개, 색 질문 있음. */
    private static final Quiz WITH_COLOR = new Quiz(List.of(
            new Question(1, "(임시) 질문 1", false, List.of(
                    new Choice(1, "(임시) 1-1", List.of(score("t0", 2, "(임시) 가"))),
                    new Choice(2, "(임시) 1-2", List.of(score("t4", 2, "(임시) 나"), score("t5", 1, "(임시) 다"))),
                    new Choice(3, "상관없어요", List.of()))),
            new Question(2, "(임시) 색 질문", true, List.of(
                    new Choice(1, "(임시) 색", List.of(score("t5", 1, "(임시) 색 이유"))),
                    new Choice(2, "상관없어요", List.of()))),
            new Question(3, "(임시) 질문 3", false, List.of(
                    new Choice(1, "(임시) 3-1", List.of(score("t9", 1, "(임시) 라"))),
                    new Choice(2, "상관없어요", List.of())))));

    /** 질문 1개, 선택지 2개, 색 질문 없음. */
    private static final Quiz WITHOUT_COLOR = new Quiz(List.of(
            new Question(1, "(임시) 하나뿐인 질문", false, List.of(
                    new Choice(1, "(임시) 하나뿐인 선택지", List.of(score("t7", 1, "(임시) 이유"))),
                    new Choice(2, "상관없어요", List.of())))));

    @Test
    void AC_F2_16_색_질문이_있는_견본에서_질문과_결과가_나온다() {
        assertThat(TeamQuizResponse.of(WITH_COLOR).questions()).extracting(q -> q.choices().size())
                .containsExactly(3, 2, 2);

        // t4 = 2, t5 = 1+1 = 2, 색이 맞는 t5가 앞. t9 = 0. 질문 1은 t5가 써서 t4는 남은 답이 없다
        assertThat(result(WITH_COLOR, new Answer(1, 2), new Answer(2, 1), new Answer(3, 2)))
                .containsExactly("t5: (임시) 다. (임시) 색 이유", "t4: 고른 답과 잘 맞는 팀이에요");
    }

    @Test
    void AC_F2_16_질문이_하나이고_색_질문이_없는_견본에서도_질문과_결과가_나온다() {
        assertThat(TeamQuizResponse.of(WITHOUT_COLOR)).isEqualTo(new TeamQuizResponse(List.of(
                new TeamQuizResponse.Question(1, "(임시) 하나뿐인 질문", List.of(
                        new TeamQuizResponse.Choice(1, "(임시) 하나뿐인 선택지"),
                        new TeamQuizResponse.Choice(2, "상관없어요"))))));

        assertThat(result(WITHOUT_COLOR, new Answer(1, 1))).containsExactly("t7: (임시) 이유");
        assertThat(result(WITHOUT_COLOR, new Answer(1, 2))).isEmpty();
    }

    @Test
    void AC_F2_16_답은_어떤_순서로_보내도_된다() {
        assertThat(result(WITH_COLOR, new Answer(3, 2), new Answer(1, 2), new Answer(2, 1)))
                .containsExactly("t5: (임시) 다. (임시) 색 이유", "t4: 고른 답과 잘 맞는 팀이에요");
    }

    private static List<String> result(Quiz quiz, Answer... answers) {
        List<Picked> picked = quiz.pick(List.of(answers));
        List<String> teams = TeamRanking.rank(picked, TEAMS);
        List<String> reasons = new ReasonWriter(List::getFirst).write(picked, teams);
        return IntStream.range(0, teams.size())
                .mapToObj(i -> teams.get(i) + ": " + reasons.get(i)).toList();
    }
}
