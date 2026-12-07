package com.whatisyagu.team;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 구장 이름으로 만드는 검색 링크. 저장하지 않는다 (AC-F1-06). */
final class StadiumLinks {

    private static final String MAP = "https://map.naver.com/p/search/";
    private static final String SEARCH = "https://search.naver.com/search.naver?query=";

    private StadiumLinks() {
    }

    static String map(String stadiumName) {
        // 주소 경로에 들어가므로 빈칸은 + 가 아니라 %20 이다
        return MAP + encode(stadiumName).replace("+", "%20");
    }

    static String food(String stadiumName) {
        return SEARCH + encode(stadiumName + " 먹거리");
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
