package com.whatisyagu.team;

import com.whatisyagu.common.ApiException;
import com.whatisyagu.domain.FeaturedPlayer;
import com.whatisyagu.domain.KoreanSeriesWinner;
import com.whatisyagu.domain.PlayerStat;
import com.whatisyagu.domain.PositionGroup;
import com.whatisyagu.domain.Team;
import com.whatisyagu.domain.TeamNote;
import com.whatisyagu.domain.TeamStanding;
import com.whatisyagu.record.PlayerSearchLink;
import com.whatisyagu.record.StandingsResponse;
import com.whatisyagu.record.TeamSummary;
import com.whatisyagu.record.YoutubeSearchLink;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class TeamService {

    private final EntityManager em;

    TeamService(EntityManager em) {
        this.em = em;
    }

    @Transactional(readOnly = true)
    TeamDetailResponse get(String code) {
        Team team = em.createQuery("select t from Team t join fetch t.stadium where t.code = :code", Team.class)
                .setParameter("code", code)
                .getResultStream().findFirst()
                .orElseThrow(ApiException::notFound);
        return new TeamDetailResponse(
                team.getCode(), team.getShortName(), team.getFullName(), team.getCity(), team.getMainColor(),
                team.getOfficialSiteUrl(),
                championships(team),
                standing(team),
                featuredPlayers(team),
                notes(team),
                topPlayers(team),
                new TeamDetailResponse.CheerSong(team.getCheerSongTitle(),
                        YoutubeSearchLink.teamSong(team.getFullName(), team.getCheerSongTitle())),
                stadium(team));
    }

    /** 우승 횟수는 저장하지 않고 우승 목록에서 센다 (AC-F1-03). */
    private TeamDetailResponse.Championships championships(Team team) {
        List<TeamDetailResponse.Title> years = em
                .createQuery("select w from KoreanSeriesWinner w where w.team = :team order by w.year",
                        KoreanSeriesWinner.class)
                .setParameter("team", team)
                .getResultStream()
                .map(w -> new TeamDetailResponse.Title(w.getYear(), w.getWinnerNameThen(), w.getNote()))
                .toList();
        return new TeamDetailResponse.Championships(years.size(), years);
    }

    /** 가장 최근 시즌의 성적. 값은 순위표와 같은 표에서 읽는다 (AC-F1-23). */
    private TeamDetailResponse.Standing standing(Team team) {
        return em.createQuery("select s from TeamStanding s where s.team = :team order by s.season desc",
                        TeamStanding.class)
                .setParameter("team", team)
                .setMaxResults(1)
                .getResultStream().findFirst()
                .map(s -> {
                    KoreanSeriesWinner winner = em.find(KoreanSeriesWinner.class, s.getSeason());
                    boolean champion = winner != null && winner.getTeam() != null
                            && winner.getTeam().getCode().equals(team.getCode());
                    var row = new StandingsResponse.Row(s.getRank(), summary(team), s.getGames(), s.getWins(),
                            s.getLosses(), s.getDraws(), s.getWinPct(), s.getGamesBehind(), s.getStreak(),
                            s.getTeamAvg(), s.getTeamEra(), champion);
                    return new TeamDetailResponse.Standing(s.getSeason(), s.getAsOf(), winner != null, row);
                })
                .orElse(null);
    }

    /** 가장 최근에 고른 해의 대표 선수를 적은 순서대로 (AC-F1-04). */
    private TeamDetailResponse.FeaturedPlayers featuredPlayers(Team team) {
        List<FeaturedPlayer> rows = em.createQuery("""
                        select f from FeaturedPlayer f join fetch f.player
                        where f.team = :team
                          and f.season = (select max(x.season) from FeaturedPlayer x where x.team = :team)
                        order by f.displayOrder
                        """, FeaturedPlayer.class)
                .setParameter("team", team)
                .getResultList();
        List<TeamDetailResponse.Featured> players = rows.stream()
                .map(f -> new TeamDetailResponse.Featured(f.getPlayer().getName(), f.getPlayer().getPositionGroup(),
                        f.getFact(), PlayerSearchLink.of(f.getPlayer().getName(), team.getFullName()),
                        f.getPlayer().getPositionGroup() == PositionGroup.BATTER
                                ? YoutubeSearchLink.playerSong(f.getPlayer().getName()) : null))
                .toList();
        return new TeamDetailResponse.FeaturedPlayers(rows.isEmpty() ? null : rows.get(0).getSeason(), players);
    }

    private List<String> notes(Team team) {
        return em.createQuery("""
                        select n from TeamNote n
                        where n.team = :team
                          and n.season = (select max(x.season) from TeamNote x where x.team = :team)
                        order by n.id
                        """, TeamNote.class)
                .setParameter("team", team)
                .getResultStream()
                .map(TeamNote::getNote)
                .toList();
    }

    /** 최근 시즌 TOP 5에 든 선수 중 지금 이 팀 선수 (D-088). 높은 순위, 든 부문이 많은 순 (AC-F1-22). */
    private List<TeamDetailResponse.TopPlayer> topPlayers(Team team) {
        List<PlayerStat> rows = em.createQuery("""
                        select s from PlayerStat s join fetch s.player
                        where s.player.team = :team and s.season = (select max(x.season) from PlayerStat x)
                        order by s.rank, s.player.name
                        """, PlayerStat.class)
                .setParameter("team", team)
                .getResultList();
        Map<String, List<PlayerStat>> byPlayer = new LinkedHashMap<>();
        rows.forEach(s -> byPlayer.computeIfAbsent(s.getPlayer().getName(), k -> new ArrayList<>()).add(s));
        return byPlayer.entrySet().stream()
                .sorted(Comparator
                        .comparingInt((Map.Entry<String, List<PlayerStat>> e) -> e.getValue().get(0).getRank())
                        .thenComparing(e -> -e.getValue().size()))
                .map(e -> new TeamDetailResponse.TopPlayer(
                        e.getKey(),
                        PlayerSearchLink.of(e.getKey(), team.getFullName()),
                        e.getValue().stream()
                                .sorted(Comparator.comparingInt(PlayerStat::getRank)
                                        .thenComparing(PlayerStat::getStat))
                                .map(s -> new TeamDetailResponse.TopRecord(s.getStat().code(),
                                        s.getStat().koreanName(), s.getRank(), s.getValueText()))
                                .toList()))
                .toList();
    }

    private TeamDetailResponse.Stadium stadium(Team team) {
        var stadium = team.getStadium();
        List<TeamSummary> sharedWith = em
                .createQuery("select t from Team t where t.stadium = :stadium and t <> :team order by t.id", Team.class)
                .setParameter("stadium", stadium)
                .setParameter("team", team)
                .getResultStream()
                .map(TeamService::summary)
                .toList();
        return new TeamDetailResponse.Stadium(stadium.getName(), stadium.getNote(), sharedWith,
                stadium.getOpenedYear(), stadium.getCapacity(),
                stadium.getRoof() == null ? null : stadium.getRoof().name(),
                stadium.getLatitude(), stadium.getLongitude(),
                StadiumLinks.map(stadium.getName(), stadium.getLatitude(), stadium.getLongitude()),
                StadiumLinks.food(stadium.getName()));
    }

    private static TeamSummary summary(Team t) {
        return new TeamSummary(t.getCode(), t.getShortName(), t.getFullName(), t.getMainColor());
    }
}
