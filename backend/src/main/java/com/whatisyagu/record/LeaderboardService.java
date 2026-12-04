package com.whatisyagu.record;

import com.whatisyagu.common.ApiException;
import com.whatisyagu.domain.PlayerStat;
import com.whatisyagu.domain.StatCategory;
import com.whatisyagu.domain.Team;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class LeaderboardService {

    private final PlayerStatRepository stats;
    private final KoreanSeriesLookup koreanSeries;

    LeaderboardService(PlayerStatRepository stats, KoreanSeriesLookup koreanSeries) {
        this.stats = stats;
        this.koreanSeries = koreanSeries;
    }

    @Transactional(readOnly = true)
    LeaderboardResponse get(String statCode, Integer season) {
        StatCategory stat = StatCategory.fromCode(statCode).orElseThrow(ApiException::notFound);
        int target = season != null ? season : stats.findLatestSeason().orElseThrow(ApiException::notFound);
        List<PlayerStat> rows = stats.findBoard(stat, target);
        if (rows.isEmpty()) {
            throw ApiException.notFound();
        }
        List<LeaderboardResponse.Row> players = rows.stream().map(this::toRow).toList();
        return new LeaderboardResponse(
                target,
                rows.get(0).getAsOf(),
                koreanSeries.existsByYear(target),
                stat.code(),
                stat.koreanName(),
                stat.group(),
                players);
    }

    private LeaderboardResponse.Row toRow(PlayerStat s) {
        Team t = s.getTeam();
        return new LeaderboardResponse.Row(
                s.getRank(),
                s.getPlayer().getName(),
                new LeaderboardResponse.TeamSummary(t.getCode(), t.getShortName(), t.getFullName(), t.getMainColor()),
                s.getValue(),
                s.getValueText(),
                null, // 기록 기준표(stat_guides.csv)가 아직 없다. 생기면 구간을 찾아 붙인다 (AC-F1-09)
                PlayerSearchLink.of(s.getPlayer().getName(), t.getFullName()));
    }
}
