package com.whatisyagu.record;

import com.whatisyagu.common.ApiException;
import com.whatisyagu.domain.KoreanSeriesWinner;
import com.whatisyagu.domain.Team;
import com.whatisyagu.domain.TeamStanding;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StandingsService {

    private final TeamStandingRepository standings;
    private final KoreanSeriesLookup koreanSeries;

    StandingsService(TeamStandingRepository standings, KoreanSeriesLookup koreanSeries) {
        this.standings = standings;
        this.koreanSeries = koreanSeries;
    }

    @Transactional(readOnly = true)
    StandingsResponse get(Integer season) {
        int target = season != null ? season : standings.findLatestSeason().orElseThrow(ApiException::notFound);
        List<TeamStanding> rows = standings.findBoard(target);
        if (rows.isEmpty()) {
            throw ApiException.notFound();
        }
        // 우승팀은 1위와 따로 표시한다 (AC-F1-02). 현대처럼 지금 구단이 없는 해는 어느 팀에도 붙지 않는다.
        Optional<KoreanSeriesWinner> winner = koreanSeries.findWinner(target);
        String winnerCode = winner.map(KoreanSeriesWinner::getTeam).map(Team::getCode).orElse(null);
        List<StandingsResponse.Row> teams = rows.stream().map(s -> toRow(s, winnerCode)).toList();
        return new StandingsResponse(target, rows.get(0).getAsOf(), winner.isPresent(), teams);
    }

    private StandingsResponse.Row toRow(TeamStanding s, String winnerCode) {
        Team t = s.getTeam();
        return new StandingsResponse.Row(
                s.getRank(),
                new TeamSummary(t.getCode(), t.getShortName(), t.getFullName(), t.getMainColor()),
                s.getGames(), s.getWins(), s.getLosses(), s.getDraws(),
                s.getWinPct(), s.getGamesBehind(), s.getStreak(), s.getTeamAvg(), s.getTeamEra(),
                t.getCode().equals(winnerCode));
    }
}
