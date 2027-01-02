package com.whatisyagu.quiz;

import static com.whatisyagu.quiz.QuizFixtures.TEAMS;
import static com.whatisyagu.quiz.QuizFixtures.score;
import static org.assertj.core.api.Assertions.assertThat;

import com.whatisyagu.content.QuizFile;
import com.whatisyagu.content.SampleContent;
import com.whatisyagu.quiz.Quiz.Choice;
import com.whatisyagu.quiz.Quiz.Question;
import com.whatisyagu.quiz.QuizBalance.Result;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** L1 단위: 쏠림 검사 (F2 명세 6.4). 기대값은 답을 하나씩 손으로 따라가 셌다. */
@Tag("F2")
class QuizBalanceTest {

    /**
     * 답은 2 × 2 = 4가지다.
     * (1,1) t0=2 t1=3 → t1, t0. t1이 질문 1을 써서 t0은 기본 문장
     * (1,2) 2점 동점, 번호 합 3 → t0, t1. t0이 질문 1을 써서 t1은 기본 문장
     * (2,1) t1. (2,2) 팀 없음
     */
    private static final Quiz QUIZ = new Quiz(List.of(
            new Question(1, "(임시) 질문", false, List.of(
                    new Choice(1, "임시 구장", List.of(score("t0", 2, "이유"), score("t1", 2, "이유", "(임시) 이유"))),
                    new Choice(2, "상관없어요", List.of()))),
            new Question(2, "질문", false, List.of(
                    new Choice(1, "(임시) 선택지", List.of(score("t1", 1, "이유"))),
                    new Choice(2, "상관없어요", List.of())))));

    @TempDir
    Path dir;

    @Test
    void 명세_6_4_가능한_답을_모두_계산해_1위와_나온_수와_기본_문장을_센다() {
        Result r = QuizBalance.analyze(QUIZ, TEAMS, 4, 1);

        assertThat(r.sampled()).isFalse();
        assertThat(r.checked()).isEqualTo(4);
        assertThat(r.first()).isEqualTo(Map.of("t0", 1L, "t1", 2L));
        assertThat(r.shown()).isEqualTo(Map.of("t0", 2L, "t1", 3L));
        assertThat(r.noTeam()).isEqualTo(1);
        assertThat(r.cards()).isEqualTo(5);
        assertThat(r.fallbackCards()).isEqualTo(2);
        assertThat(r.fallbackAnswers()).isEqualTo(2);
    }

    @Test
    void 명세_6_4_비율과_한_번도_1위가_아닌_팀을_알린다() {
        String report = QuizBalance.report(QUIZ, TEAMS, QuizBalance.analyze(QUIZ, TEAMS, 4, 1));

        assertThat(report).contains("가능한 답 4가지를 모두 계산했다",
                "| t0 | 25.0% | 50.0% |", "| t1 | 50.0% | 75.0% |", "| t2 | 0.0% | 0.0% |",
                "한 번도 1위가 되지 않은 팀: t2, t3, t4, t5, t6, t7, t8, t9\n",
                "(모두 \"상관없어요\"): 25.0%",
                "나온 팀의 40.0%, 하나라도 나온 답은 50.0%");
    }

    @Test
    void 명세_6_4_드물게_나온_것은_0퍼센트로_적지_않는다() {
        assertThat(QuizBalance.percent(0, 10_000)).isEqualTo("0.0%");
        assertThat(QuizBalance.percent(9, 10_000)).isEqualTo("0.1% 미만");
        assertThat(QuizBalance.percent(10, 10_000)).isEqualTo("0.1%");
    }

    @Test
    void 명세_6_4_답이_너무_많으면_뽑아서_계산했다고_알리고_다시_돌려도_같다() {
        Result r = QuizBalance.analyze(QUIZ, TEAMS, 3, 1000);

        assertThat(r.sampled()).isTrue();
        assertThat(r.checked()).isEqualTo(1000);
        assertThat(r.first().values().stream().mapToLong(n -> n).sum() + r.noTeam()).isEqualTo(1000);
        assertThat(r.first().get("t1")).isBetween(400L, 600L); // 모두 계산하면 50%
        assertThat(QuizBalance.analyze(QUIZ, TEAMS, 3, 1000)).isEqualTo(r);
        assertThat(QuizBalance.report(QUIZ, TEAMS, r)).contains("가능한 답 4가지가 너무 많아 1,000개를 뽑아 계산했다");
    }

    @Test
    void 명세_6_4_임시_글이_남은_곳을_알리고_임시_구장은_잡지_않는다() {
        assertThat(QuizBalance.temporaryTexts(QUIZ)).containsExactly(
                "질문 1: (임시) 질문", "질문 1 > 선택지 1 > t1 이유: (임시) 이유", "질문 2 > 선택지 1: (임시) 선택지");
    }

    @Test
    void 명세_6_4_파일에서_읽은_견본도_계산한다() throws Exception {
        SampleContent.copyWithQuiz(dir, "one-question-no-color.yaml");
        QuizFile file = QuizFile.read(dir);

        // 답은 NC 아니면 "상관없어요" 둘뿐이다
        Result r = QuizBalance.analyze(QuizBalance.toQuiz(file), file.teamOrder(), 10, 1);
        assertThat(r.checked()).isEqualTo(2);
        assertThat(r.first()).isEqualTo(Map.of("NC", 1L));
        assertThat(r.noTeam()).isEqualTo(1);
    }
}
