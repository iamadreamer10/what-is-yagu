package com.whatisyagu.record;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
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
class StatGuideApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void AC_F1_12_타자_투수_기준표가_기준_시즌과_함께_나온다() throws Exception {
        mvc.perform(get("/api/stat-guides"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.basisSeason").value(2026))
                .andExpect(jsonPath("$.batter", hasSize(8)))
                .andExpect(jsonPath("$.pitcher", hasSize(7)))
                // TOP 5 화면과 같은 부문 순서
                .andExpect(jsonPath("$.batter[*].stat", contains("avg", "hr", "rbi", "r", "sb", "obp", "slg", "ops")))
                .andExpect(jsonPath("$.pitcher[*].stat", contains("era", "w", "hld", "sv", "so", "ip", "whip")));
    }

    @Test
    void AC_F1_12_등급_부문은_좋은_구간부터_구간이_나온다() throws Exception {
        mvc.perform(get("/api/stat-guides"))
                .andExpect(jsonPath("$.batter[1].statName").value("홈런"))
                .andExpect(jsonPath("$.batter[1].better").value("HIGH"))
                .andExpect(jsonPath("$.batter[1].bands", hasSize(5)))
                .andExpect(jsonPath("$.batter[1].bands[0].grade").value(1))
                .andExpect(jsonPath("$.batter[1].bands[0].minValue").value(40))
                .andExpect(jsonPath("$.batter[1].bands[0].maxValue").value(nullValue()))
                .andExpect(jsonPath("$.batter[1].bands[0].label").value("홈런왕 유력"))
                .andExpect(jsonPath("$.batter[1].bands[0].explanation").value(nullValue())) // D-100
                .andExpect(jsonPath("$.batter[1].bands[2].termSlugs", contains("batting-order")))
                .andExpect(jsonPath("$.pitcher[0].better").value("LOW"))
                .andExpect(jsonPath("$.pitcher[0].bands[0].maxValue").value(3.0));
    }

    @Test
    void AC_F1_12_설명_부문은_구간_없이_어떻게_쌓이나와_용어가_나온다() throws Exception {
        mvc.perform(get("/api/stat-guides"))
                .andExpect(jsonPath("$.batter[5].statName").value("출루율"))
                .andExpect(jsonPath("$.batter[5].better").value(nullValue()))
                .andExpect(jsonPath("$.batter[5].bands", empty()))
                .andExpect(jsonPath("$.batter[5].note").isNotEmpty())
                .andExpect(jsonPath("$.batter[5].termSlugs", contains("hit", "walk", "hit-by-pitch")))
                // 등급 부문에도 설명(규정타석)이 붙을 수 있다
                .andExpect(jsonPath("$.batter[0].bands", hasSize(5)))
                .andExpect(jsonPath("$.batter[0].note").isNotEmpty());
    }
}
