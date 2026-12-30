package com.whatisyagu.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.whatisyagu.content.ContentSet.QuizChoiceRow;
import com.whatisyagu.content.ContentSet.QuizQuestionRow;
import com.whatisyagu.content.ContentSet.QuizScoreRow;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * L1 단위: 응원팀 알맹이 파일 읽기와 검사 (F2 명세 6.6). DB 없음.
 * 테스트용 견본을 한 곳만 틀리게 바꿔서 본다. 진짜 quiz.yaml 의 내용에는 기대지 않는다 (명세 6.5).
 */
@Tag("F2")
class QuizParserTest {

    static final Path SAMPLES = Path.of("src/test/resources/quiz");
    static final Set<String> TEAMS = Set.of("KT", "삼성", "KIA", "LG", "두산", "SSG", "롯데", "NC", "한화", "키움");

    @TempDir
    Path dir;

    // ---- 읽기 ----

    @Test
    void AC_F2_16_질문_3개와_색_질문이_있는_견본을_적은_순서대로_읽는다() {
        List<QuizQuestionRow> quiz = parseSample("three-questions.yaml");

        assertThat(quiz).extracting(QuizQuestionRow::text).containsExactly("견본 질문 1", "견본 색 질문", "견본 질문 3");
        assertThat(quiz).extracting(QuizQuestionRow::color).containsExactly(false, true, false);
        assertThat(quiz.get(0).choices().get(0).scores()).containsExactly(
                new QuizScoreRow("KT", 3, List.of("견본 이유 가")),
                new QuizScoreRow("삼성", 2, List.of("견본 이유 나", "견본 이유 다")));
    }

    @Test
    void AC_F2_16_질문도_선택지도_하나이고_색_질문이_없는_견본을_읽는다() {
        assertThat(parseSample("one-question-no-color.yaml")).containsExactly(
                new QuizQuestionRow("견본 질문 하나", false, List.of(
                        new QuizChoiceRow("견본 선택지 하나", List.of(new QuizScoreRow("NC", 1, List.of("견본 이유")))),
                        new QuizChoiceRow("상관없어요", List.of()))));
    }

    @Test
    void AC_F2_16_질문마다_마지막_선택지로_상관없어요가_붙고_점수가_없다() {
        List<QuizQuestionRow> quiz = parseSample("three-questions.yaml");

        assertThat(quiz).extracting(q -> q.choices().size()).containsExactly(3, 2, 4); // 적은 수 + 1
        assertThat(quiz).allSatisfy(q ->
                assertThat(q.choices().getLast()).isEqualTo(new QuizChoiceRow("상관없어요", List.of())));
    }

    // ---- 1개 이상 ----

    @Test
    void AC_F2_11_질문이_없으면_잡는다() {
        assertThat(problems("questions: []\n")).containsExactly("quiz.yaml: 질문이 없다 (questions, 1개 이상)");
    }

    @Test
    void AC_F2_11_빈_파일이면_잡는다() {
        assertThat(problems("# 설명만 있다\n")).containsExactly("quiz.yaml: questions 칸이 있어야 한다");
    }

    @Test
    void AC_F2_11_선택지가_없으면_잡는다() {
        assertThat(problems("questions:\n  - text: 견본 질문\n    choices: []\n"))
                .containsExactly("quiz.yaml 질문 1: 선택지가 없다 (choices, 1개 이상)");
    }

    @Test
    void AC_F2_11_어울리는_팀이_없는_선택지를_잡는다() {
        assertThat(problems("questions:\n  - text: 견본 질문\n    choices:\n      - text: 견본 선택지\n        teams: []\n"))
                .containsExactly("quiz.yaml 질문 1 > 선택지 1: 어울리는 팀이 없다 (teams, 1개 이상)");
    }

    @Test
    void AC_F2_11_이유_문장이_없으면_잡는다() {
        assertThat(problemsAfter("reasons: [\"견본 이유 라\"]", "reasons: []"))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2 > 팀 1: 이유 문장이 없다 (reasons, 1개 이상)");
    }

    @Test
    void AC_F2_11_목록이어야_할_칸에_글_하나만_적으면_잡는다() {
        assertThat(problemsAfter("reasons: [\"견본 이유 라\"]", "reasons: 견본 이유 라"))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2 > 팀 1: reasons 은(는) 목록이어야 한다");
    }

    // ---- 빠진 칸, 빈 글, 글자 수 ----

    @Test
    void AC_F2_11_빠진_칸을_잡는다() {
        assertThat(problems("questions:\n  - choices:\n      - teams:\n          - {}\n")).containsExactly(
                "quiz.yaml 질문 1: text 이(가) 비었다",
                "quiz.yaml 질문 1 > 선택지 1: text 이(가) 비었다",
                "quiz.yaml 질문 1 > 선택지 1 > 팀 1: team 이(가) 비었다",
                "quiz.yaml 질문 1 > 선택지 1 > 팀 1: score 이(가) 비었다",
                "quiz.yaml 질문 1 > 선택지 1 > 팀 1: 이유 문장이 없다 (reasons, 1개 이상)");
    }

    @Test
    void AC_F2_11_글이_비어_있으면_잡는다() {
        assertThat(problemsAfter("text: 견본 질문 1", "text: \"  \""))
                .containsExactly("quiz.yaml 질문 1: text 이(가) 비었다");
        assertThat(problemsAfter("text: 견본 선택지 1-2", "text: \"\""))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2: text 이(가) 비었다");
        assertThat(problemsAfter("\"견본 이유 다\"", "\" \""))
                .containsExactly("quiz.yaml 질문 1 > 선택지 1 > 팀 2: 이유 2 이(가) 비었다");
    }

    @Test
    void AC_F2_11_글자_수를_넘으면_잡고_꼭_맞으면_받는다() {
        assertThat(problemsAfter("견본 질문 1", "가".repeat(100))).isEmpty();
        assertThat(problemsAfter("견본 질문 1", "가".repeat(101)))
                .containsExactly("quiz.yaml 질문 1: text 은(는) 100자까지다 (지금 101자)");
        assertThat(problemsAfter("견본 선택지 1-2", "가".repeat(50))).isEmpty();
        assertThat(problemsAfter("견본 선택지 1-2", "가".repeat(51)))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2: text 은(는) 50자까지다 (지금 51자)");
        assertThat(problemsAfter("견본 이유 라", "가".repeat(100))).isEmpty();
        assertThat(problemsAfter("견본 이유 라", "가".repeat(101)))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2 > 팀 1: 이유 1 은(는) 100자까지다 (지금 101자)");
    }

    @Test
    void AC_F2_11_글_칸에_숫자를_적으면_잡는다() {
        assertThat(problemsAfter("text: 견본 질문 1", "text: 2026"))
                .containsExactly("quiz.yaml 질문 1: text 이(가) 글이 아니다 (2026). 따옴표로 감싼다");
    }

    // ---- 점수 ----

    @Test
    void AC_F2_11_점수가_1_이상의_정수가_아니면_잡는다() {
        for (String wrong : List.of("0", "-1", "1.5", "\"3\"", "많이", "99999999999")) {
            assertThat(problemsAfter("team: KIA, score: 2", "team: KIA, score: " + wrong)).as(wrong)
                    .containsExactly("quiz.yaml 질문 1 > 선택지 2 > 팀 1: score 은(는) 1 이상의 정수다 ("
                            + wrong.replace("\"", "") + ")");
        }
    }

    // ---- 팀 ----

    @Test
    void AC_F2_11_없는_팀_이름을_잡는다() {
        assertThat(problemsAfter("team: KIA", "team: 없는팀"))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2 > 팀 1: 없는 팀 이름이다 (없는팀)");
    }

    @Test
    void AC_F2_11_한_선택지에_같은_팀이_두_번_나오면_잡는다() {
        assertThat(problemsAfter("team: 삼성", "team: KT"))
                .containsExactly("quiz.yaml 질문 1 > 선택지 1 > 팀 2: KT 이(가) 한 선택지에 두 번 나온다");
    }

    // ---- 색 질문, "상관없어요", 모르는 칸 ----

    @Test
    void AC_F2_11_색_질문이_두_개면_잡는다() {
        assertThat(problemsAfter("text: 견본 질문 3", "text: 견본 질문 3\n    color: true"))
                .containsExactly("quiz.yaml 질문 3: 색 질문은 하나만 둔다 (질문 2도 색 질문이다)");
    }

    @Test
    void AC_F2_11_color_칸이_true가_아닌_글이면_잡는다() {
        assertThat(problemsAfter("color: true", "color: 빨강"))
                .containsExactly("quiz.yaml 질문 2: color 는 true 만 쓴다. 색 질문이 아니면 적지 않는다 (빨강)");
    }

    @Test
    void AC_F2_11_상관없어요를_직접_적으면_잡는다() {
        String expected = "quiz.yaml 질문 1 > 선택지 2: \"상관없어요\"는 적지 않는다. 프로그램이 맨 끝에 붙인다";
        assertThat(problemsAfter("견본 선택지 1-2", "상관없어요")).containsExactly(expected);
        assertThat(problemsAfter("견본 선택지 1-2", "상관 없어요")).containsExactly(expected);
    }

    @Test
    void AC_F2_11_모르는_칸을_어느_자리에서나_잡는다() {
        assertThat(problemsAfter("questions:", "version: 1\nquestions:"))
                .containsExactly("quiz.yaml: 모르는 칸이다 (version)");
        assertThat(problemsAfter("text: 견본 질문 1", "text: 견본 질문 1\n    colour: true"))
                .containsExactly("quiz.yaml 질문 1: 모르는 칸이다 (colour)");
        assertThat(problemsAfter("text: 견본 선택지 1-2", "text: 견본 선택지 1-2\n        reason: 이유"))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2: 모르는 칸이다 (reason)");
        assertThat(problemsAfter("team: KIA,", "team: KIA, point: 1,"))
                .containsExactly("quiz.yaml 질문 1 > 선택지 2 > 팀 1: 모르는 칸이다 (point)");
    }

    // ---- 읽을 수 없는 파일 ----

    @Test
    void AC_F2_11_YAML로_읽을_수_없으면_몇_번째_줄인지_알려_준다() {
        // 7번째 줄의 여는 괄호를 닫지 않았다
        assertThat(problemsAfter("reasons: [\"견본 이유 가\"] }", "reasons: [\"견본 이유 가\" }"))
                .singleElement().asString().startsWith("quiz.yaml 7번째 줄: YAML로 읽을 수 없다");
        // 들여쓰기에 탭을 썼다
        assertThat(problems("questions:\n\t- text: 견본 질문\n"))
                .singleElement().asString().startsWith("quiz.yaml 2번째 줄: YAML로 읽을 수 없다");
        // 쓸 수 없는 제어 문자
        assertThat(problems("questions:\n  - text: 견본\u0007질문\n"))
                .containsExactly("quiz.yaml 2번째 줄: YAML로 읽을 수 없다 (쓸 수 없는 글자 U+0007)");
    }

    @Test
    void AC_F2_11_한_자리에_같은_칸을_두_번_적으면_잡는다() {
        assertThat(problemsAfter("text: 견본 질문 1", "text: 견본 질문 1\n    text: 견본 질문 또"))
                .singleElement().asString().startsWith("quiz.yaml 4번째 줄: YAML로 읽을 수 없다");
    }

    @Test
    void AC_F2_11_자바_객체를_만들라는_표시는_받지_않는다() {
        assertThat(problemsAfter("text: 견본 질문 1", "text: !!java.io.File [\"/tmp\"]"))
                .singleElement().asString().startsWith("quiz.yaml 3번째 줄: YAML로 읽을 수 없다");
    }

    @Test
    void AC_F2_11_UTF_8이_아니면_잡는다() throws IOException {
        Path file = dir.resolve("quiz.yaml");
        Files.write(file, sample("three-questions.yaml").getBytes(Charset.forName("MS949")));
        List<String> problems = new ArrayList<>();
        QuizParser.parse(file, TEAMS, problems);
        assertThat(problems).containsExactly("quiz.yaml: UTF-8 글자가 아닌 곳이 있다. UTF-8로 저장한다");
    }

    @Test
    void AC_F2_11_틀린_곳을_모두_모아_알린다() {
        String text = sample("three-questions.yaml")
                .replace("team: KIA, score: 2", "team: 없는팀, score: 0")
                .replace("견본 색 1", "상관없어요")
                .replace("text: 견본 질문 3", "text: ");
        assertThat(problems(text)).containsExactly(
                "quiz.yaml 질문 1 > 선택지 2 > 팀 1: 없는 팀 이름이다 (없는팀)",
                "quiz.yaml 질문 1 > 선택지 2 > 팀 1: score 은(는) 1 이상의 정수다 (0)",
                "quiz.yaml 질문 2 > 선택지 1: \"상관없어요\"는 적지 않는다. 프로그램이 맨 끝에 붙인다",
                "quiz.yaml 질문 3: text 이(가) 비었다");
    }

    // ---- 도우미 ----

    private static List<QuizQuestionRow> parseSample(String name) {
        List<String> problems = new ArrayList<>();
        List<QuizQuestionRow> quiz = QuizParser.parse(SAMPLES.resolve(name), TEAMS, problems);
        assertThat(problems).isEmpty();
        return quiz;
    }

    /** 견본에서 한 곳만 바꾼다. 바꿀 곳이 하나가 아니면 테스트가 틀린 것이다. */
    private List<String> problemsAfter(String from, String to) {
        String text = sample("three-questions.yaml");
        assertThat(text.split(Pattern.quote(from), -1)).as("바꿀 곳이 하나여야 한다: " + from).hasSize(2);
        return problems(text.replace(from, to));
    }

    private List<String> problems(String yaml) {
        try {
            Path file = Files.writeString(dir.resolve("quiz.yaml"), yaml, StandardCharsets.UTF_8);
            List<String> problems = new ArrayList<>();
            QuizParser.parse(file, TEAMS, problems);
            return problems;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String sample(String name) {
        try {
            return Files.readString(SAMPLES.resolve(name), StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
