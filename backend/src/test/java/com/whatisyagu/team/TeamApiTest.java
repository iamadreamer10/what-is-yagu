package com.whatisyagu.team;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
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
class TeamApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void AC_F1_03_우승_횟수와_연도가_우승_목록과_같다() throws Exception {
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("삼성 라이온즈"))
                .andExpect(jsonPath("$.officialSiteUrl").value("https://www.samsunglions.com"))
                .andExpect(jsonPath("$.championships.count").value(9))
                .andExpect(jsonPath("$.championships.years", hasSize(9)))
                .andExpect(jsonPath("$.championships.years[0].year").value(1985))
                .andExpect(jsonPath("$.championships.years[8].year").value(2026));
    }

    @Test
    void AC_F1_04_대표_선수_3명이_적은_순서와_사실_한_줄로_나온다() throws Exception {
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(jsonPath("$.featuredPlayers.season").value(2026))
                .andExpect(jsonPath("$.featuredPlayers.players[*].name", contains("원태인", "강민호", "최형우")))
                .andExpect(jsonPath("$.featuredPlayers.players[0].positionGroup").value("PITCHER"))
                .andExpect(jsonPath("$.featuredPlayers.players[0].fact").value("2024 공동 다승왕"))
                .andExpect(jsonPath("$.featuredPlayers.players[0].searchUrl",
                        startsWith("https://search.naver.com/")))
                .andExpect(jsonPath("$.featuredPlayers.players[0].source").doesNotExist());
    }

    @Test
    void AC_F1_05_팀_응원가는_제목과_유튜브_검색_링크로_나온다() throws Exception {
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(jsonPath("$.cheerSong.title").value("엘도라도"))
                .andExpect(jsonPath("$.cheerSong.youtubeSearchUrl").value(
                        "https://www.youtube.com/results?search_query=%EC%82%BC%EC%84%B1+%EB%9D%BC%EC%9D%B4%EC%98%A8%EC%A6%88+%EC%97%98%EB%8F%84%EB%9D%BC%EB%8F%84"));
    }

    @Test
    void AC_F1_26_대표_선수_중_타자만_응원가_검색_링크가_있다() throws Exception {
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(jsonPath("$.featuredPlayers.players[0].positionGroup").value("PITCHER"))
                .andExpect(jsonPath("$.featuredPlayers.players[0].cheerSongSearchUrl", nullValue()))
                .andExpect(jsonPath("$.featuredPlayers.players[1].positionGroup").value("BATTER"))
                .andExpect(jsonPath("$.featuredPlayers.players[1].cheerSongSearchUrl").value(
                        "https://www.youtube.com/results?search_query=%EA%B0%95%EB%AF%BC%ED%98%B8+%EC%9D%91%EC%9B%90%EA%B0%80"));
    }

    @Test
    void AC_F1_24_구장_개장_연도_좌석_수_지붕_좌표가_원자료와_같다() throws Exception {
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(jsonPath("$.stadium.latitude").value(35.8411))
                .andExpect(jsonPath("$.stadium.longitude").value(128.6815))
                .andExpect(jsonPath("$.stadium.mapUrl").value(
                        "https://map.kakao.com/link/map/%EB%8C%80%EA%B5%AC%EC%82%BC%EC%84%B1%EB%9D%BC%EC%9D%B4%EC%98%A8%EC%A6%88%ED%8C%8C%ED%81%AC,35.8411,128.6815"))
                .andExpect(jsonPath("$.stadium.openedYear").value(2016))
                .andExpect(jsonPath("$.stadium.capacity").value(24274))
                .andExpect(jsonPath("$.stadium.roof").value("OUTDOOR"))
                .andExpect(jsonPath("$.stadium.source").doesNotExist());
        mvc.perform(get("/api/teams/kiwoom"))
                .andExpect(jsonPath("$.stadium.roof").value("DOME"));
        mvc.perform(get("/api/teams/doosan"))
                .andExpect(jsonPath("$.stadium.capacity").value(18000));
    }

    @Test
    void AC_F1_25_특이사항이_원자료와_같고_없으면_빈_목록이다() throws Exception {
        mvc.perform(get("/api/teams/ssg"))
                .andExpect(jsonPath("$.notes", contains("2027 시즌부터 구자욱 합류 (FA 8년 308억)")));
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(jsonPath("$.notes", hasSize(0)));
    }

    @Test
    void AC_F1_22_TOP5에_든_지금_소속_선수가_나오고_옮긴_선수는_새_팀에_나온다() throws Exception {
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(jsonPath("$.topPlayers[*].name", contains("김재윤", "디아즈", "이승민", "김지찬")));
        // 구자욱은 삼성에서 낸 기록을 가지고 SSG 상세에 나온다 (D-088)
        mvc.perform(get("/api/teams/ssg"))
                .andExpect(jsonPath("$.topPlayers[0].name").value("구자욱"))
                .andExpect(jsonPath("$.topPlayers[0].records", hasSize(4)))
                .andExpect(jsonPath("$.topPlayers[0].records[0].stat").value("avg"))
                .andExpect(jsonPath("$.topPlayers[0].records[0].statName").value("타율"))
                .andExpect(jsonPath("$.topPlayers[0].records[0].rank").value(1))
                .andExpect(jsonPath("$.topPlayers[0].records[0].valueText").value("0.371"));
    }

    @Test
    void AC_F1_23_최근_시즌_성적이_순위표와_같다() throws Exception {
        mvc.perform(get("/api/teams/samsung"))
                .andExpect(jsonPath("$.standing.season").value(2026))
                .andExpect(jsonPath("$.standing.asOf").value("2026-10-12"))
                .andExpect(jsonPath("$.standing.final").value(true))
                .andExpect(jsonPath("$.standing.row.rank").value(2))
                .andExpect(jsonPath("$.standing.row.wins").value(83))
                .andExpect(jsonPath("$.standing.row.losses").value(58))
                .andExpect(jsonPath("$.standing.row.draws").value(3))
                .andExpect(jsonPath("$.standing.row.winPct").value(0.589))
                .andExpect(jsonPath("$.standing.row.teamAvg").value(0.273))
                .andExpect(jsonPath("$.standing.row.teamEra").value(4.31))
                .andExpect(jsonPath("$.standing.row.koreanSeriesWinner").value(true));
    }

    @Test
    void AC_F1_07_LG와_두산_상세에_같은_구장과_서로의_팀이_나온다() throws Exception {
        mvc.perform(get("/api/teams/lg"))
                .andExpect(jsonPath("$.stadium.name").value("잠실 종합운동장 주경기장 (임시)"))
                .andExpect(jsonPath("$.stadium.note", notNullValue()))
                .andExpect(jsonPath("$.stadium.sharedWith[*].code", contains("doosan")));
        mvc.perform(get("/api/teams/doosan"))
                .andExpect(jsonPath("$.stadium.name").value("잠실 종합운동장 주경기장 (임시)"))
                .andExpect(jsonPath("$.stadium.sharedWith[*].code", contains("lg")));
    }

    @Test
    void AC_F1_17_아직_없는_값은_빈_값으로_200이다() throws Exception {
        mvc.perform(get("/api/teams/kiwoom"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.championships.count").value(0))
                .andExpect(jsonPath("$.championships.years", hasSize(0)))
                .andExpect(jsonPath("$.notes", hasSize(0)))
                .andExpect(jsonPath("$.stadium.sharedWith", hasSize(0)));
    }

    @Test
    void AC_F1_16_없는_팀은_404와_traceId다() throws Exception {
        mvc.perform(get("/api/teams/xyz"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.traceId", notNullValue()));
    }
}
