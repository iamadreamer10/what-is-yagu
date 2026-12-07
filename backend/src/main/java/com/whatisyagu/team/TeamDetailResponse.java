package com.whatisyagu.team;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.whatisyagu.domain.PositionGroup;
import com.whatisyagu.record.StandingsResponse;
import com.whatisyagu.record.TeamSummary;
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

    public record Featured(String name, PositionGroup positionGroup, String fact, String searchUrl) {
    }

    public record TopPlayer(String name, String searchUrl, List<TopRecord> records) {
    }

    public record TopRecord(String stat, String statName, int rank, String valueText) {
    }

    public record CheerSong(String title, String youtubeUrl) {
    }

    public record Stadium(String name, String note, List<TeamSummary> sharedWith, Integer openedYear,
            Integer capacity, String roof, String mapSearchUrl, String foodSearchUrl) {
    }
}
