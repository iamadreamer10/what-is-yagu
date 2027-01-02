package com.whatisyagu.quiz;

import static com.whatisyagu.quiz.QuizFixtures.TEAMS;
import static com.whatisyagu.quiz.QuizFixtures.answer;
import static com.whatisyagu.quiz.QuizFixtures.colorAnswer;
import static com.whatisyagu.quiz.QuizFixtures.noPreference;
import static com.whatisyagu.quiz.QuizFixtures.score;
import static org.assertj.core.api.Assertions.assertThat;

import com.whatisyagu.quiz.Quiz.Picked;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** L1 단위: 이유 한 줄을 고르는 순서 (F2 명세 6.3). 랜덤 자리에는 첫 문장이나 끝 문장을 고르는 것을 끼운다. */
@Tag("F2")
class ReasonWriterTest {

    private static final ReasonPicker FIRST = List::getFirst;
    private static final ReasonPicker LAST = List::getLast;

    // ---- 답 고르기 ----

    @Test
    void AC_F2_07_점수가_높은_답으로_만든다() {
        // 점수가 먼저다. 2번 답은 받는 팀이 더 많고 질문도 뒤다
        assertThat(write(List.of("t1"),
                answer(1, 1, score("t1", 1, "(임시) 1점")),
                answer(2, 1, score("t1", 3, "(임시) 3점"), score("t2", 1))))
                .containsExactly("(임시) 3점");
    }

    @Test
    void AC_F2_07_점수가_같으면_받는_팀이_적은_답으로_만든다() {
        assertThat(write(List.of("t1"),
                answer(1, 1, score("t1", 2, "(임시) 두 팀"), score("t2", 1)),
                answer(2, 1, score("t1", 2, "(임시) 한 팀"))))
                .containsExactly("(임시) 한 팀");
    }

    @Test
    void AC_F2_07_받는_팀_수도_같으면_앞선_질문으로_만든다() {
        assertThat(write(List.of("t1"),
                answer(2, 1, score("t1", 2, "(임시) 질문 2")),
                answer(1, 1, score("t1", 2, "(임시) 질문 1"))))
                .containsExactly("(임시) 질문 1");
    }

    @Test
    void AC_F2_07_앞_팀이_이유로_쓴_질문은_건너뛴다() {
        // t1이 질문 1을 쓴다. t2는 질문 1이 3점이지만 질문 2로 만든다. t3은 둘 다 막혀 질문 3으로 만든다
        assertThat(write(List.of("t1", "t2", "t3"),
                answer(1, 1, score("t1", 3, "(임시) t1-1"), score("t2", 3, "(임시) t2-1"), score("t3", 3, "(임시) t3-1")),
                answer(2, 1, score("t2", 1, "(임시) t2-2"), score("t3", 2, "(임시) t3-2")),
                answer(3, 1, score("t3", 1, "(임시) t3-3"))))
                .containsExactly("(임시) t1-1", "(임시) t2-2", "(임시) t3-3");
    }

    // ---- 색 ----

    @Test
    void AC_F2_07_색도_맞으면_색_문장이_뒤에_붙고_여러_팀에_나와도_된다() {
        assertThat(write(List.of("t1", "t2", "t3"),
                answer(1, 1, score("t1", 3, "(임시) 이유 가")),
                colorAnswer(2, 1, score("t1", 1, "(임시) 색 가"), score("t2", 1, "(임시) 색 나")),
                answer(3, 1, score("t2", 2, "(임시) 이유 나")),
                answer(4, 1, score("t3", 2, "(임시) 이유 다"))))
                .containsExactly("(임시) 이유 가. (임시) 색 가", "(임시) 이유 나. (임시) 색 나", "(임시) 이유 다");
    }

    @Test
    void AC_F2_07_색_점수가_더_높아도_색은_덤이다() {
        assertThat(write(List.of("t1"),
                answer(1, 1, score("t1", 1, "(임시) 이유")),
                colorAnswer(2, 1, score("t1", 9, "(임시) 색"))))
                .containsExactly("(임시) 이유. (임시) 색");
    }

    @Test
    void AC_F2_07_이유가_문장_부호로_끝나면_마침표를_더하지_않는다() {
        assertThat(write(List.of("t1"),
                answer(1, 1, score("t1", 1, "(임시) 이유!")),
                colorAnswer(2, 1, score("t1", 1, "(임시) 색"))))
                .containsExactly("(임시) 이유! (임시) 색");
    }

    // ---- 랜덤 ----

    @Test
    void AC_F2_07_이유_문장이_여러_개면_고른_문장만_달라지고_팀과_순서는_같다() {
        List<Picked> picked = List.of(
                answer(1, 1, score("t1", 3, "(임시) 가", "(임시) 나"), score("t2", 2, "(임시) 다", "(임시) 라")),
                answer(2, 1, score("t2", 1, "(임시) 마", "(임시) 바", "(임시) 사")));
        // t1 = 3, t2 = 2+1 = 3 동점. 번호 합 2 → t2부터. t2는 질문 1(2점)을 쓰고 t1은 남은 답이 없다
        List<String> teams = TeamRanking.rank(picked, TEAMS);
        assertThat(teams).containsExactly("t2", "t1");

        assertThat(new ReasonWriter(FIRST).write(picked, teams)).containsExactly("(임시) 다", "고른 답과 잘 맞는 팀이에요");
        assertThat(new ReasonWriter(LAST).write(picked, teams)).containsExactly("(임시) 라", "고른 답과 잘 맞는 팀이에요");
        for (int i = 0; i < 50; i++) {
            List<String> random = new ReasonWriter(new RandomReasonPicker()).write(picked, teams);
            assertThat(random).hasSize(2);
            assertThat(random.get(0)).isIn("(임시) 다", "(임시) 라");
            assertThat(random.get(1)).isEqualTo("고른 답과 잘 맞는 팀이에요");
        }
    }

    @Test
    void AC_F2_07_랜덤은_목록에_있는_문장만_고르고_모든_문장이_나온다() {
        List<String> reasons = List.of("(임시) 가", "(임시) 나", "(임시) 다");
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 1000; i++) { // 하나라도 안 나올 확률은 (2/3)^1000 의 3배보다 작다
            seen.add(new RandomReasonPicker().pick(reasons));
        }
        assertThat(seen).containsExactlyInAnyOrderElementsOf(reasons);
    }

    // ---- 쓸 답이 없을 때 ----

    @Test
    void AC_F2_08_쓸_답이_없고_색만_맞으면_색_문장만_나온다() {
        assertThat(write(List.of("t1", "t2"),
                answer(1, 1, score("t1", 3, "(임시) t1"), score("t2", 2, "(임시) t2")),
                colorAnswer(2, 1, score("t2", 1, "(임시) 색 문장"))))
                .containsExactly("(임시) t1", "(임시) 색 문장");
    }

    @Test
    void AC_F2_08_색도_맞지_않으면_고른_답과_잘_맞는_팀이에요가_나온다() {
        assertThat(write(List.of("t1", "t2"),
                answer(1, 1, score("t1", 3, "(임시) t1"), score("t2", 2, "(임시) t2")),
                colorAnswer(2, 1, score("t9", 1, "(임시) 색 문장"))))
                .containsExactly("(임시) t1", "고른 답과 잘 맞는 팀이에요");
    }

    @Test
    void AC_F2_08_색_질문만_답했으면_모든_팀이_색_문장이다() {
        assertThat(write(List.of("t1", "t2"),
                noPreference(1, 3),
                colorAnswer(2, 1, score("t1", 2, "(임시) 색 가"), score("t2", 2, "(임시) 색 나"))))
                .containsExactly("(임시) 색 가", "(임시) 색 나");
    }

    private static List<String> write(List<String> teams, Picked... picked) {
        return new ReasonWriter(FIRST).write(List.of(picked), teams);
    }
}
