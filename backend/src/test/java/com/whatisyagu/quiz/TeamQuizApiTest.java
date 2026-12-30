package com.whatisyagu.quiz;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.whatisyagu.TestcontainersConfiguration;
import com.whatisyagu.content.ContentImportService;
import com.whatisyagu.content.SampleContent;
import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * L3 API: HTTP부터 실제 DB(Testcontainers)까지. 견본을 적재해 본다. 이름의 #숫자는 F2 명세 7번 상태 코드 표의 번호다.
 * 테스트마다 견본을 넣고 끝나면 되돌린다.
 */
@Tag("F2")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class TeamQuizApiTest {

    /** three-questions.yaml 에서 모두 "상관없어요". 선택지 수가 2·1·3이라 마지막 번호는 3·2·4다. */
    private static final String ALL_NEUTRAL = answers("1,3", "2,2", "3,4");

    @Autowired
    MockMvc mvc;

    @Autowired
    ContentImportService importService;

    @Autowired
    EntityManager em;

    @MockitoSpyBean
    ReasonPicker picker;

    @TempDir
    Path dir;

    @BeforeEach
    void 견본을_넣는다() throws Exception {
        importSample("three-questions.yaml");
    }

    // ---- GET /api/team-quiz ----

    @Test
    void AC_F2_01_질문이_순서대로_모두_나오고_마지막은_상관없어요이며_점수와_이유가_없다_상태코드_1() throws Exception {
        // STRICT 라 칸이 하나라도 더 있으면(점수, 이유, 색 질문인지, 내부 id) 실패한다
        mvc.perform(get("/api/team-quiz"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"questions": [
                          {"questionNo": 1, "text": "견본 질문 1", "choices": [
                            {"choiceNo": 1, "text": "견본 선택지 1-1"},
                            {"choiceNo": 2, "text": "견본 선택지 1-2"},
                            {"choiceNo": 3, "text": "상관없어요"}]},
                          {"questionNo": 2, "text": "견본 색 질문", "choices": [
                            {"choiceNo": 1, "text": "견본 색 1"},
                            {"choiceNo": 2, "text": "상관없어요"}]},
                          {"questionNo": 3, "text": "견본 질문 3", "choices": [
                            {"choiceNo": 1, "text": "견본 선택지 3-1"},
                            {"choiceNo": 2, "text": "견본 선택지 3-2"},
                            {"choiceNo": 3, "text": "견본 선택지 3-3"},
                            {"choiceNo": 4, "text": "상관없어요"}]}
                        ]}""", JsonCompareMode.STRICT));
    }

    // ---- POST /api/team-quiz/result 200 ----

    @Test
    void AC_F2_09_팀이_이름_이유_팀_코드_응원가_링크와_함께_오고_점수가_없다_상태코드_2() throws Exception {
        // KT = 3+1 = 4, 한화 = 4, 삼성 = 2 (4의 60%는 2.4라 빠진다). 동점이고 KT만 색이 맞는다
        JsonNode teams = result(answers("1,1", "2,1", "3,3"));

        assertThat(teams.size()).isEqualTo(2);
        assertMatched(teams.get(0), "kt", "견본 이유 가. 견본 색 이유");
        assertMatched(teams.get(1), "hanwha", "견본 이유 사");
    }

    @Test
    void AC_F2_07_이유_문장이_달라져도_팀과_순서는_같다() throws Exception {
        // KT = 3, 삼성 = 2 (3의 60%는 1.8). 질문 1은 KT가 써서 삼성은 남은 답이 없다
        String both = answers("1,1", "2,2", "3,4");
        for (int i = 0; i < 5; i++) {
            JsonNode teams = result(both);
            assertThat(teams.size()).isEqualTo(2);
            assertMatched(teams.get(0), "kt", "견본 이유 가");
            assertMatched(teams.get(1), "samsung", "고른 답과 잘 맞는 팀이에요");
        }
        // 고르는 부분을 바꿔 끼우면 문장만 바뀐다
        doAnswer(call -> "(임시) 바꿔 끼운 문장").when(picker).pick(anyList());
        JsonNode teams = result(both);
        assertThat(teams.size()).isEqualTo(2);
        assertMatched(teams.get(0), "kt", "(임시) 바꿔 끼운 문장");
        assertMatched(teams.get(1), "samsung", "고른 답과 잘 맞는 팀이에요");
    }

    @Test
    void AC_F2_06_모두_상관없어요면_200과_빈_목록이다_상태코드_3() throws Exception {
        send(ALL_NEUTRAL)
                .andExpect(status().isOk())
                .andExpect(content().json("{\"teams\": []}", JsonCompareMode.STRICT));
    }

    @Test
    void AC_F2_16_질문이_하나이고_색_질문이_없는_견본으로_바꿔도_질문과_결과가_나온다() throws Exception {
        importSample("one-question-no-color.yaml");

        mvc.perform(get("/api/team-quiz"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"questions": [{"questionNo": 1, "text": "견본 질문 하나", "choices": [
                          {"choiceNo": 1, "text": "견본 선택지 하나"}, {"choiceNo": 2, "text": "상관없어요"}]}]}""",
                        JsonCompareMode.STRICT));
        JsonNode teams = result(answers("1,1"));
        assertThat(teams.size()).isEqualTo(1);
        assertMatched(teams.get(0), "nc", "견본 이유");
    }

    // ---- POST /api/team-quiz/result 400 ----

    @Test
    void AC_F2_10_답이_빠지면_400과_traceId다_상태코드_4() throws Exception {
        badRequest(answers("1,1", "2,1"));
        badRequest("{\"answers\": []}");
    }

    @Test
    void AC_F2_10_한_질문에_두_번_답하면_400과_traceId다_상태코드_5() throws Exception {
        badRequest(answers("1,1", "2,1", "2,2")); // 3번이 빠졌다
        badRequest(answers("1,1", "2,1", "3,1", "3,1")); // 모두 답하고 하나 더
    }

    @Test
    void AC_F2_10_없는_선택지면_400과_traceId다_상태코드_6() throws Exception {
        badRequest(answers("1,0", "2,1", "3,1"));
        badRequest(answers("1,4", "2,1", "3,1")); // 질문 1의 마지막은 3번
        badRequest(answers("1,-1", "2,1", "3,1"));
    }

    @Test
    void AC_F2_10_없는_질문이면_400과_traceId다_상태코드_7() throws Exception {
        badRequest(answers("1,1", "2,1", "4,1")); // 3번 대신 4번
        badRequest(answers("1,1", "2,1", "3,1", "4,1")); // 모두 답하고 없는 질문 하나 더
        badRequest(answers("0,1", "2,1", "3,1"));
    }

    @Test
    void AC_F2_10_본문이_없으면_400과_traceId다_상태코드_8() throws Exception {
        expectBadRequest(mvc.perform(post("/api/team-quiz/result")));
        expectBadRequest(mvc.perform(post("/api/team-quiz/result").contentType(MediaType.APPLICATION_JSON)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"읽을 수 없는 글", "{\"answers\": [", "null", "[]", "{}", "{\"answers\": null}",
            "{\"answers\": \"글\"}", "{\"answers\": [null, null, null]}"})
    void AC_F2_10_본문을_읽을_수_없거나_답이_비면_400과_traceId다_상태코드_8(String body) throws Exception {
        badRequest(body);
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "\"글\"", "\"1\"", "\"\"", "1.5", "1.0", "true", "[1]", "{}", "99999999999"})
    void AC_F2_10_번호_자리에_정수가_아닌_값이_오면_400과_traceId다_상태코드_8(String value) throws Exception {
        String rest = ", {\"questionNo\": 2, \"choiceNo\": 1}, {\"questionNo\": 3, \"choiceNo\": 1}]}";
        badRequest("{\"answers\": [{\"questionNo\": 1, \"choiceNo\": " + value + "}" + rest);
        badRequest("{\"answers\": [{\"questionNo\": " + value + ", \"choiceNo\": 1}" + rest);
    }

    @Test
    void AC_F2_10_번호_칸이_없으면_400과_traceId다_상태코드_8() throws Exception {
        String rest = ", {\"questionNo\": 2, \"choiceNo\": 1}, {\"questionNo\": 3, \"choiceNo\": 1}]}";
        badRequest("{\"answers\": [{\"questionNo\": 1}" + rest);
        badRequest("{\"answers\": [{\"choiceNo\": 1}" + rest);
    }

    // ---- 500 ----

    @Test
    void 예상_못_한_오류면_500이고_서버_로그에_같은_traceId가_있다_상태코드_9(CapturedOutput output) throws Exception {
        doThrow(new IllegalStateException("테스트가 낸 오류")).when(picker).pick(anyList());

        String body = send(answers("1,1", "2,1", "3,3"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("잠시 뒤에 다시 시도해 주세요"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        String traceId = JsonMapper.shared().readTree(body).get("traceId").asString();
        assertThat(traceId).isNotBlank();
        assertThat(output).contains("traceId=" + traceId);
    }

    // ---- 도우미 ----

    /** "질문,선택지" 를 요청 본문으로. */
    private static String answers(String... pairs) {
        List<String> items = List.of(pairs).stream().map(p -> p.split(","))
                .map(p -> "{\"questionNo\": " + p[0] + ", \"choiceNo\": " + p[1] + "}").toList();
        return "{\"answers\": [" + String.join(", ", items) + "]}";
    }

    private ResultActions send(String body) throws Exception {
        return mvc.perform(post("/api/team-quiz/result").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private JsonNode result(String body) throws Exception {
        String json = send(body).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonMapper.shared().readTree(json).get("teams");
    }

    /** 칸이 api.yaml 의 것뿐이고(점수가 없다), 팀 정보와 응원가가 F1 팀 상세와 같다. */
    private void assertMatched(JsonNode matched, String code, String reason) throws Exception {
        assertThat(matched.propertyNames()).containsExactlyInAnyOrder("team", "reason", "cheerSong");
        assertThat(matched.get("reason").asString()).isEqualTo(reason);

        JsonNode f1 = JsonMapper.shared().readTree(mvc.perform(get("/api/teams/" + code))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
        JsonNode team = matched.get("team");
        assertThat(team.propertyNames()).containsExactlyInAnyOrder("code", "shortName", "fullName", "mainColor");
        assertThat(team.get("code").asString()).isEqualTo(code);
        team.propertyNames().forEach(name -> assertThat(team.get(name)).isEqualTo(f1.get(name)));

        JsonNode song = matched.get("cheerSong");
        assertThat(song.propertyNames()).containsExactlyInAnyOrder("title", "youtubeSearchUrl");
        assertThat(song.get("youtubeSearchUrl").asString())
                .startsWith("https://www.youtube.com/results?search_query=");
        assertThat(song).isEqualTo(f1.get("cheerSong"));
    }

    private void badRequest(String body) throws Exception {
        expectBadRequest(send(body));
    }

    private static void expectBadRequest(ResultActions actions) throws Exception {
        actions.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    private void importSample(String name) throws Exception {
        SampleContent.copyWithQuiz(dir, name);
        importService.importFrom(dir);
        em.flush();
        em.clear();
    }
}
