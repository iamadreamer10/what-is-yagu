package com.whatisyagu.record;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.whatisyagu.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** L3 API: HTTP부터 실제 DB(Testcontainers)까지. 시작할 때 진짜 content/ 가 들어가 있다. */
@Tag("F1")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LeaderboardApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void AC_F1_08_TOP5가_원자료_순위대로_나온다() throws Exception {
        mvc.perform(get("/api/leaderboards/hr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stat").value("hr"))
                .andExpect(jsonPath("$.statName").value("홈런"))
                .andExpect(jsonPath("$.group").value("BATTER"))
                .andExpect(jsonPath("$.players", hasSize(5)))
                .andExpect(jsonPath("$.players[0].rank").value(1))
                .andExpect(jsonPath("$.players[0].name").value("김도영"))
                .andExpect(jsonPath("$.players[0].team.shortName").value("KIA"))
                .andExpect(jsonPath("$.players[0].valueText").value("45"))
                .andExpect(jsonPath("$.players[4].name").value("나성범"));
    }

    @Test
    void AC_F1_08_동률은_같은_순위로_모두_나와_5명보다_많을_수_있다() throws Exception {
        mvc.perform(get("/api/leaderboards/w"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.players", hasSize(7)))
                .andExpect(jsonPath("$.players[0].rank").value(1))
                .andExpect(jsonPath("$.players[1].rank").value(1))
                .andExpect(jsonPath("$.players[2].rank").value(3))
                .andExpect(jsonPath("$.players[4].rank").value(5))
                .andExpect(jsonPath("$.players[6].rank").value(5));
    }

    @Test
    void AC_F1_10_이닝은_표기_그대로_나오고_계산용_값은_소수로_읽는다() throws Exception {
        mvc.perform(get("/api/leaderboards/ip"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.group").value("PITCHER"))
                .andExpect(jsonPath("$.players[2].valueText").value("172 2/3"))
                .andExpect(jsonPath("$.players[2].value").value(172.667));
    }

    @Test
    void AC_F1_11_선수_링크는_이름과_팀_정식_이름의_네이버_검색이다() throws Exception {
        mvc.perform(get("/api/leaderboards/hr"))
                .andExpect(jsonPath("$.players[0].searchUrl",
                        is("https://search.naver.com/search.naver?query="
                                + "%EA%B9%80%EB%8F%84%EC%98%81+KIA+%ED%83%80%EC%9D%B4%EA%B1%B0%EC%A6%88")));
    }

    @Test
    void AC_F1_18_시즌과_기준_날짜와_최종_여부가_함께_나온다() throws Exception {
        mvc.perform(get("/api/leaderboards/hr"))
                .andExpect(jsonPath("$.season").value(2026))
                .andExpect(jsonPath("$.asOf").value("2026-10-12"))
                .andExpect(jsonPath("$.final").value(true));
        mvc.perform(get("/api/leaderboards/hr").param("season", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.season").value(2026));
    }

    @Test
    void AC_F1_17_기준표가_없는_부문은_guide가_null이다() throws Exception {
        mvc.perform(get("/api/leaderboards/hr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.players[0].guide", nullValue()));
    }

    @Test
    void AC_F1_16_없는_부문은_404와_traceId를_준다() throws Exception {
        mvc.perform(get("/api/leaderboards/xyz"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.traceId", notNullValue()));
    }

    @Test
    void AC_F1_16_기록이_없는_시즌은_404다() throws Exception {
        mvc.perform(get("/api/leaderboards/hr").param("season", "1999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 숫자가_아닌_시즌은_400이다() throws Exception {
        mvc.perform(get("/api/leaderboards/hr").param("season", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.traceId", notNullValue()));
    }
}
