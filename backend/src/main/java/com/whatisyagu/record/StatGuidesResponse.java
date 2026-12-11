package com.whatisyagu.record;

import com.whatisyagu.domain.StatDirection;
import java.math.BigDecimal;
import java.util.List;

/** `GET /api/stat-guides` 응답 (api.yaml StatGuidesResponse). */
public record StatGuidesResponse(int basisSeason, List<Card> batter, List<Card> pitcher) {

    /**
     * 부문 카드 하나. 등급 부문(타율·홈런·도루·평균자책점)은 bands 가 있고 better 가 있다.
     * 설명 부문은 bands 가 비고 better 가 null 이다 (D-098). note 는 "어떻게 쌓이나" 설명.
     */
    public record Card(String stat, String statName, StatDirection better, List<Band> bands, String note,
            List<String> termSlugs) {
    }

    /** 구간 하나. maxValue 가 null 이면 끝이 없다. explanation 은 없으면 null (D-100). */
    public record Band(int grade, BigDecimal minValue, BigDecimal maxValue, String label, String explanation,
            List<String> termSlugs) {
    }
}
