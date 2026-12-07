package com.whatisyagu.record;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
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
class StandingsApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void AC_F1_01_순위표는_승률_순_10개_팀이고_숫자가_원자료와_같다() throws Exception {
        mvc.perform(get("/api/standings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teams", hasSize(10)))
                .andExpect(jsonPath("$.teams[0].rank").value(1))
                .andExpect(jsonPath("$.teams[0].team.code").value("kt"))
                .andExpect(jsonPath("$.teams[0].games").value(144))
                .andExpect(jsonPath("$.teams[0].wins").value(90))
                .andExpect(jsonPath("$.teams[0].losses").value(49))
                .andExpect(jsonPath("$.teams[0].draws").value(5))
                .andExpect(jsonPath("$.teams[0].winPct").value(0.647))
                .andExpect(jsonPath("$.teams[0].gamesBehind").value(0.0))
                .andExpect(jsonPath("$.teams[0].streak").value("10승"))
                .andExpect(jsonPath("$.teams[1].team.code").value("samsung"))
                .andExpect(jsonPath("$.teams[9].rank").value(10))
                .andExpect(jsonPath("$.teams[9].team.code").value("kiwoom"))
                .andExpect(jsonPath("$.teams[9].teamEra").value(5.30));
    }

    @Test
    void AC_F1_02_우승팀_표시는_1위가_아닌_한국시리즈_우승팀_하나에만_붙는다() throws Exception {
        mvc.perform(get("/api/standings"))
                .andExpect(jsonPath("$.teams[0].team.code").value("kt"))
                .andExpect(jsonPath("$.teams[0].koreanSeriesWinner").value(false))
                .andExpect(jsonPath("$.teams[1].team.code").value("samsung"))
                .andExpect(jsonPath("$.teams[1].koreanSeriesWinner").value(true))
                .andExpect(jsonPath("$.teams[?(@.koreanSeriesWinner == true)]", hasSize(1)));
    }

    @Test
    void AC_F1_18_시즌과_기준_날짜와_최종_여부가_함께_나온다() throws Exception {
        mvc.perform(get("/api/standings"))
                .andExpect(jsonPath("$.season").value(2026))
                .andExpect(jsonPath("$.asOf").value("2026-10-12"))
                .andExpect(jsonPath("$.final").value(true));
        mvc.perform(get("/api/standings").param("season", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.season").value(2026));
    }

    @Test
    void AC_F1_16_기록이_없는_시즌은_404와_traceId를_준다() throws Exception {
        mvc.perform(get("/api/standings").param("season", "1999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.traceId", notNullValue()));
    }

    @Test
    void 숫자가_아닌_시즌은_400이다() throws Exception {
        mvc.perform(get("/api/standings").param("season", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}
