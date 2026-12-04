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

    public record Row(int rank, String name, TeamSummary team, BigDecimal value, String valueText,
            Guide guide, String searchUrl) {
    }

    public record TeamSummary(String code, String shortName, String fullName, String mainColor) {
    }

    /** 기준표 구간. 기준표가 없는 부문이면 Row.guide가 null이다. */
    public record Guide(int grade, String label) {
    }
}
