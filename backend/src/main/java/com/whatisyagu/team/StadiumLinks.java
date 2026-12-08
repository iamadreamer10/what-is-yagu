package com.whatisyagu.team;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 구장 이름(과 좌표)으로 만드는 링크. 저장하지 않는다 (AC-F1-06). */
final class StadiumLinks {

    private static final String MAP_PIN = "https://map.kakao.com/link/map/";
    private static final String MAP_SEARCH = "https://map.kakao.com/link/search/";
    private static final String SEARCH = "https://search.naver.com/search.naver?query=";

    private StadiumLinks() {
    }

    /** 좌표가 있으면 그 자리에 핀을 꽂은 카카오맵, 없으면 구장 이름 검색 (D-095). */
    static String map(String stadiumName, Double latitude, Double longitude) {
        // 주소 경로에 들어가므로 빈칸은 + 가 아니라 %20 이다
        String name = encode(stadiumName).replace("+", "%20");
        if (latitude == null || longitude == null) {
            return MAP_SEARCH + name;
        }
        return MAP_PIN + name + "," + latitude + "," + longitude;
    }

    static String food(String stadiumName) {
        return SEARCH + encode(stadiumName + " 먹거리");
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
