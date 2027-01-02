package com.whatisyagu.team;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.whatisyagu.domain.PositionGroup;
import com.whatisyagu.domain.Team;
import com.whatisyagu.record.StandingsResponse;
import com.whatisyagu.record.TeamSummary;
import com.whatisyagu.record.YoutubeSearchLink;
import java.time.LocalDate;
import java.util.List;

/** `GET /api/teams/{code}` 응답 (api.yaml TeamDetail). */
public record TeamDetailResponse(
        String code,
        String shortName,
        String fullName,
        String city,
        String mainColor,
        String officialSiteUrl,
        Championships championships,
        Standing standing,
        FeaturedPlayers featuredPlayers,
        List<String> notes,
        List<TopPlayer> topPlayers,
        CheerSong cheerSong,
        Stadium stadium) {

    public record Championships(int count, List<Title> years) {
    }

    public record Title(int year, String nameThen, String note) {
    }

    public record Standing(int season, LocalDate asOf, @JsonProperty("final") boolean fin,
            StandingsResponse.Row row) {
    }

    /** season은 고른 해. 아직 없으면 null. */
    public record FeaturedPlayers(Integer season, List<Featured> players) {
    }

    /** cheerSongSearchUrl 은 타자만. 투수는 null (D-061, D-092). */
    public record Featured(String name, PositionGroup positionGroup, String fact, String searchUrl,
            String cheerSongSearchUrl) {
    }

    public record TopPlayer(String name, String searchUrl, List<TopRecord> records) {
    }

    public record TopRecord(String stat, String statName, int rank, String valueText) {
    }

    /** title 은 아직 안 골랐으면 null. 링크는 늘 있다: 유튜브 검색 (D-092). */
    public record CheerSong(String title, String youtubeSearchUrl) {

        public static CheerSong of(Team team) {
            return new CheerSong(team.getCheerSongTitle(),
                    YoutubeSearchLink.teamSong(team.getFullName(), team.getCheerSongTitle()));
        }
    }

    /** latitude·longitude 는 모르면 null. 그때 mapUrl 은 이름 검색이다 (D-095). */
    public record Stadium(String name, String note, List<TeamSummary> sharedWith, Integer openedYear,
            Integer capacity, String roof, Double latitude, Double longitude, String mapUrl,
            String foodSearchUrl) {
    }
}
