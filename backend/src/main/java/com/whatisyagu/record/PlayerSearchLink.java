package com.whatisyagu.record;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 선수 이름 링크: "선수 이름 + 팀 정식 이름" 네이버 검색 (AC-F1-11, D-046). */
public final class PlayerSearchLink {

    private static final String BASE = "https://search.naver.com/search.naver?query=";

    private PlayerSearchLink() {
    }

    public static String of(String playerName, String teamFullName) {
        return BASE + URLEncoder.encode(playerName + " " + teamFullName, StandardCharsets.UTF_8);
    }
}
