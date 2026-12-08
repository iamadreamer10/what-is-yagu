package com.whatisyagu.record;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 응원가 링크: 영상 주소를 저장하지 않고 유튜브 검색으로 보낸다 (D-092). */
public final class YoutubeSearchLink {

    private static final String BASE = "https://www.youtube.com/results?search_query=";

    private YoutubeSearchLink() {
    }

    /** 팀 응원가: "팀 정식 이름 + 곡 제목". 곡을 아직 안 골랐으면 "팀 정식 이름 + 응원가". */
    public static String teamSong(String teamFullName, String title) {
        return of(teamFullName + " " + (title == null ? "응원가" : title));
    }

    /** 선수 응원가: "선수 이름 + 응원가". 투수는 응원가가 없어 쓰지 않는다 (D-061). */
    public static String playerSong(String playerName) {
        return of(playerName + " 응원가");
    }

    private static String of(String query) {
        return BASE + URLEncoder.encode(query, StandardCharsets.UTF_8);
    }
}
