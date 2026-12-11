package com.whatisyagu.record;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.whatisyagu.domain.PositionGroup;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** `GET /api/leaderboards/{stat}` 응답 (api.yaml LeaderboardResponse). */
public record LeaderboardResponse(
        int season,
        LocalDate asOf,
        @JsonProperty("final") boolean fin,
        String stat,
        String statName,
        PositionGroup group,
        List<Row> players) {

    /** 등급은 붙이지 않는다 (D-102). */
    public record Row(int rank, String name, TeamSummary team, BigDecimal value, String valueText,
            String searchUrl) {
    }
}
