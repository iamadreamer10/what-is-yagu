package com.whatisyagu.team;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** L1 단위: 구장 검색 링크. */
@Tag("F1")
class StadiumLinksTest {

    @Test
    void AC_F1_06_지도_링크는_구장_좌표에_핀을_꽂은_카카오맵이다() {
        String url = StadiumLinks.map("수원 KT위즈파크", 37.2997, 127.0097);
        assertThat(url).startsWith("https://map.kakao.com/link/map/").doesNotContain(" ", "+");
        assertThat(URLDecoder.decode(url, StandardCharsets.UTF_8))
                .endsWith("/link/map/수원 KT위즈파크,37.2997,127.0097");
    }

    @Test
    void AC_F1_06_좌표가_없으면_지도_링크는_구장_이름_검색이다() {
        String url = StadiumLinks.map("수원 KT위즈파크", null, null);
        assertThat(url).startsWith("https://map.kakao.com/link/search/").doesNotContain(" ", "+");
        assertThat(URLDecoder.decode(url, StandardCharsets.UTF_8)).endsWith("/link/search/수원 KT위즈파크");
    }

    @Test
    void AC_F1_06_먹거리_링크는_구장_이름과_먹거리_검색이다() {
        String url = StadiumLinks.food("사직야구장");
        assertThat(url).startsWith("https://search.naver.com/search.naver?query=");
        assertThat(URLDecoder.decode(url, StandardCharsets.UTF_8)).endsWith("query=사직야구장 먹거리");
    }
}
