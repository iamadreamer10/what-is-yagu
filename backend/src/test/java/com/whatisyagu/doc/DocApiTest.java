package com.whatisyagu.doc;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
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
class DocApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void AC_F1_13_야구_기본_목록은_목록_순서대로_본문_없이_나온다() throws Exception {
        mvc.perform(get("/api/docs").param("kind", "BASICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.docs", hasSize(29)))
                .andExpect(jsonPath("$.docs[0].slug").value("strike-ball"))
                .andExpect(jsonPath("$.docs[0].title").value("스트라이크와 볼"))
                .andExpect(jsonPath("$.docs[0].kind").value("BASICS"))
                .andExpect(jsonPath("$.docs[0].who", contains("PITCHER", "BATTER", "UMPIRE_BENCH")))
                .andExpect(jsonPath("$.docs[27].slug").value("pitcher-roles"))
                .andExpect(jsonPath("$.docs[0].definition").doesNotExist());
    }

    @Test
    void AC_F1_13_누가로_거르면_그_꼬리표가_붙은_문서만_나온다() throws Exception {
        mvc.perform(get("/api/docs").param("kind", "BASICS").param("who", "RUNNER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.docs[*].who", everyItem(hasItem("RUNNER"))))
                .andExpect(jsonPath("$.docs[*].slug", hasItem("stolen-base")))
                .andExpect(jsonPath("$.docs[*].slug").value(org.hamcrest.Matchers.not(hasItem("strike-ball"))));
    }

    @Test
    void AC_F1_13_맞는_문서가_없으면_빈_목록이다() throws Exception {
        // 리그 운영 문서가 생겨서(#60) 아직 문서가 없는 STAT_MORE 로 빈 목록을 확인한다
        mvc.perform(get("/api/docs").param("kind", "STAT_MORE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.docs", empty()));
    }

    @Test
    void AC_F1_13_리그_운영_문서는_LEAGUE로_거른다() throws Exception {
        mvc.perform(get("/api/docs").param("kind", "LEAGUE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.docs[*].slug", org.hamcrest.Matchers.contains(
                        "teams", "regular-season", "standings-rules", "postseason", "schedule")))
                .andExpect(jsonPath("$.docs[*].kind", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("LEAGUE"))));
    }

    @Test
    void AC_F1_13_없는_kind나_who_값이면_400이다() throws Exception {
        mvc.perform(get("/api/docs").param("kind", "NOPE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
        mvc.perform(get("/api/docs").param("who", "COACH"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void AC_F1_14_문서에는_정의와_풀이가_있고_밈과_영상은_있을_때만_나온다() throws Exception {
        mvc.perform(get("/api/docs/strike-ball"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("스트라이크와 볼"))
                .andExpect(jsonPath("$.definition").isNotEmpty())
                .andExpect(jsonPath("$.explanation").isNotEmpty())
                .andExpect(jsonPath("$.meme").value("\"공을 네모 안에 넣어\""))
                .andExpect(jsonPath("$.memeVideo.videoId").value("mJUuPic6N7k"))
                .andExpect(jsonPath("$.memeVideo.title").isNotEmpty())
                .andExpect(jsonPath("$.memeVideo.vertical").value(true))
                .andExpect(jsonPath("$.who", contains("PITCHER", "BATTER", "UMPIRE_BENCH")))
                .andExpect(jsonPath("$.emotions", contains("TENSE")));
        mvc.perform(get("/api/docs/double-play"))
                .andExpect(jsonPath("$.meme").value(nullValue()))
                .andExpect(jsonPath("$.memeVideo").value(nullValue()))
                .andExpect(jsonPath("$.sceneVideo.videoId").value("41KA1anIpZA"))
                .andExpect(jsonPath("$.sceneVideo.title").value("끝내기 병살타 모음"))
                .andExpect(jsonPath("$.sceneVideo.vertical").value(false))
                .andExpect(jsonPath("$.diagram").value(nullValue()))
                .andExpect(jsonPath("$.statLinks", empty()));
    }

    @Test
    void AC_F1_14_그림과_기록_읽는_법_링크는_있을_때만_나온다() throws Exception {
        mvc.perform(get("/api/docs/positions"))
                .andExpect(jsonPath("$.diagram.url").value("/images/positions.svg"))
                .andExpect(jsonPath("$.diagram.alt").isNotEmpty())
                .andExpect(jsonPath("$.emotions", empty()));
        mvc.perform(get("/api/docs/pitcher-roles"))
                .andExpect(jsonPath("$.statLinks[*].stat", contains("w", "hld", "sv")))
                .andExpect(jsonPath("$.statLinks[*].label", contains("승", "홀드", "세이브")));
    }

    @Test
    void AC_F1_15_관련_문서는_머리말_순서대로_제목과_함께_나온다() throws Exception {
        mvc.perform(get("/api/docs/double-play"))
                .andExpect(jsonPath("$.related[*].slug", contains("force-out-tag-out", "ground-fly-liner", "batted-ball-out", "positions")))
                .andExpect(jsonPath("$.related[0].title").isNotEmpty());
    }

    @Test
    void 없는_문서는_404다() throws Exception {
        mvc.perform(get("/api/docs/no-such-doc"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
