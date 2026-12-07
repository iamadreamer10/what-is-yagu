package com.whatisyagu.record;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** `GET /api/standings` 응답 (api.yaml StandingsResponse). */
public record StandingsResponse(
        int season,
        LocalDate asOf,
        @JsonProperty("final") boolean fin,
        List<Row> teams) {

    public record Row(int rank, TeamSummary team, int games, int wins, int losses, int draws,
            BigDecimal winPct, BigDecimal gamesBehind, String streak, BigDecimal teamAvg, BigDecimal teamEra,
            boolean koreanSeriesWinner) {
    }
}
