package com.whatisyagu.quiz;

import static com.whatisyagu.quiz.QuizFixtures.TEAMS;
import static com.whatisyagu.quiz.QuizFixtures.answer;
import static com.whatisyagu.quiz.QuizFixtures.colorAnswer;
import static com.whatisyagu.quiz.QuizFixtures.noPreference;
import static com.whatisyagu.quiz.QuizFixtures.score;
import static org.assertj.core.api.Assertions.assertThat;

import com.whatisyagu.quiz.Quiz.Picked;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** L1 단위: 결과를 정하는 순서 (F2 명세 6.2). 기대값은 명세를 보고 손으로 계산했다. */
@Tag("F2")
class TeamRankingTest {

    // ---- 1. 점수 더하기 ----

    @Test
    void AC_F2_02_고른_선택지의_점수를_더해_높은_팀부터_나온다() {
        // t3 = 3+3 = 6, t5 = 2+3 = 5, t7 = 4. 6의 60%는 3.6이라 모두 나온다
        assertThat(rank(
                answer(1, 1, score("t7", 4), score("t5", 2), score("t3", 3)),
                answer(2, 1, score("t5", 3), score("t3", 3))))
                .containsExactly("t3", "t5", "t7");
    }

    @Test
    void AC_F2_02_기준을_넘는_팀이_많아도_3팀까지만_나온다() {
        assertThat(rank(answer(1, 1, score("t1", 7), score("t2", 10), score("t3", 9), score("t4", 8))))
                .containsExactly("t2", "t3", "t4");
    }

    @Test
    void AC_F2_02_점수를_받은_팀이_하나나_둘뿐이면_그만큼만_나온다() {
        assertThat(rank(answer(1, 1, score("t6", 1)))).containsExactly("t6");
        assertThat(rank(answer(1, 1, score("t6", 2), score("t2", 3)))).containsExactly("t2", "t6");
    }

    // ---- 2. 색 ----

    @Test
    void AC_F2_03_점수가_같으면_색_질문에서_점수를_받은_팀이_앞이다() {
        // 둘 다 2점. 번호 합 4+6 = 10, 나머지 0 → 번호로는 t0이 앞이지만 색이 먼저다
        assertThat(rank(
                answer(1, 4, score("t0", 2), score("t9", 1)),
                colorAnswer(2, 6, score("t9", 1))))
                .containsExactly("t9", "t0");
    }

    @Test
    void AC_F2_03_색은_점수가_같을_때만_본다() {
        // t0 = 3, t9 = 1+1 = 2 (3의 60%는 1.8)
        assertThat(rank(
                answer(1, 4, score("t0", 3), score("t9", 1)),
                colorAnswer(2, 6, score("t9", 1))))
                .containsExactly("t0", "t9");
    }

    @Test
    void AC_F2_03_색_점수의_크기가_아니라_받았는지만_본다() {
        // 둘 다 3점이고 둘 다 색에서 받았다. 번호 합 1+1 = 2 → t2부터
        assertThat(rank(
                answer(1, 1, score("t2", 2)),
                colorAnswer(2, 1, score("t1", 3), score("t2", 1))))
                .containsExactly("t2", "t1");
    }

    // ---- 3. 번호 ----

    @Test
    void AC_F2_04_색으로도_안_갈리면_번호_합의_나머지_팀부터이고_끝까지_가면_첫_팀으로_이어진다() {
        // 네 팀 동점. 번호 합 3+5 = 8 → t8, t9, t0, t1 … t7 순서에서 t9, t0, t1 이 앞이고 t7 이 맨 뒤다
        assertThat(rank(
                answer(1, 3, score("t0", 1), score("t1", 1), score("t7", 1), score("t9", 1)),
                noPreference(2, 5)))
                .containsExactly("t9", "t0", "t1");
    }

    @Test
    void AC_F2_04_번호_합이_10을_넘으면_10으로_나눈_나머지를_쓴다() {
        // 번호 합 6+8 = 14, 나머지 4 → t4부터
        assertThat(rank(
                answer(1, 6, score("t3", 2), score("t4", 2), score("t5", 2)),
                noPreference(2, 8)))
                .containsExactly("t4", "t5", "t3");
    }

    @Test
    void AC_F2_04_상관없어요와_색_질문의_번호도_더한다() {
        // 1+2+1 = 4 → t4가 앞. 하나라도 빼면 2나 3이 되어 t3이 앞이다
        assertThat(rank(
                answer(1, 1, score("t2", 1), score("t3", 1), score("t4", 1)),
                noPreference(2, 2),
                colorAnswer(3, 1, score("t9", 1))))
                .containsExactly("t9", "t4", "t2");
    }

    @Test
    void AC_F2_04_같은_답이면_몇_번을_계산해도_같고_답의_순서와도_상관없다() {
        Picked first = answer(1, 3, score("t0", 1), score("t1", 1), score("t7", 1), score("t9", 1));
        Picked second = noPreference(2, 5);
        for (int i = 0; i < 20; i++) {
            assertThat(rank(first, second)).containsExactly("t9", "t0", "t1");
            assertThat(rank(second, first)).containsExactly("t9", "t0", "t1");
        }
    }

    // ---- 4. 60% ----

    @Test
    void AC_F2_05_정확히_60퍼센트면_나오고_그보다_낮으면_빠진다() {
        assertThat(rank(answer(1, 1, score("t1", 5), score("t2", 3), score("t3", 2)))).containsExactly("t1", "t2");
        assertThat(rank(answer(1, 1, score("t1", 10), score("t2", 6), score("t3", 5)))).containsExactly("t1", "t2");
        // 7의 60%는 4.2
        assertThat(rank(answer(1, 1, score("t1", 7), score("t2", 5), score("t3", 4)))).containsExactly("t1", "t2");
    }

    @Test
    void AC_F2_05_2위가_기준보다_낮으면_1위만_나온다() {
        assertThat(rank(answer(1, 1, score("t1", 2), score("t2", 1)))).containsExactly("t1");
    }

    @Test
    void AC_F2_05_점수가_커도_60퍼센트_계산이_틀리지_않는다() {
        // t1 = 40억, t2 = 24억(정확히 60%), t3 = 24억 - 1
        assertThat(rank(
                answer(1, 1, score("t1", 2_000_000_000), score("t2", 1_200_000_000), score("t3", 1_200_000_000)),
                answer(2, 1, score("t1", 2_000_000_000), score("t2", 1_200_000_000), score("t3", 1_199_999_999))))
                .containsExactly("t1", "t2");
    }

    // ---- 5. 점수를 받은 팀이 없거나 색뿐 ----

    @Test
    void AC_F2_06_모두_상관없어요면_팀이_없다() {
        assertThat(rank(noPreference(1, 3), noPreference(2, 2), noPreference(3, 4))).isEmpty();
    }

    @Test
    void AC_F2_02_색_질문만_답해도_색에서_점수를_받은_팀이_나온다() {
        // 번호 합 3+1+2 = 6 → t6부터 돌면 t8, t2
        assertThat(rank(
                noPreference(1, 3),
                colorAnswer(2, 1, score("t2", 2), score("t8", 2)),
                noPreference(3, 2)))
                .containsExactly("t8", "t2");
    }

    private static List<String> rank(Picked... picked) {
        return TeamRanking.rank(List.of(picked), TEAMS);
    }
}
