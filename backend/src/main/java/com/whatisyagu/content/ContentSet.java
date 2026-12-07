package com.whatisyagu.content;

import com.whatisyagu.domain.PositionGroup;
import com.whatisyagu.domain.StatCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** 검사를 마친 content/ 의 내용. DB에 넣기 전의 모습이다. */
record ContentSet(
        List<TeamRow> teams,
        List<WinnerRow> winners,
        List<StandingRow> standings,
        List<StatRow> stats,
        List<FeaturedRow> featured,
        List<NoteRow> notes,
        List<TransferRow> transfers) {

    record TeamRow(String code, String shortName, String fullName, String city, String stadiumName,
            String stadiumNote, String mainColor, String officialSiteUrl) {
    }

    /** teamShortName 이 null 이면 이어받은 구단이 없다 (현대). */
    record WinnerRow(int year, String teamShortName, String winnerNameThen, String note) {
    }

    record StandingRow(int season, LocalDate asOf, int rank, String teamShortName, int games, int wins,
            int losses, int draws, BigDecimal winPct, BigDecimal gamesBehind, String streak,
            BigDecimal teamAvg, BigDecimal teamEra) {
    }

    record StatRow(int season, LocalDate asOf, StatCategory stat, int rank, String playerName,
            String teamShortName, BigDecimal value, String valueText) {
    }

    record FeaturedRow(int season, String teamShortName, String playerName, PositionGroup group,
            int displayOrder, String fact, String source) {
    }

    /** 기록을 낸 뒤 팀을 옮긴 선수 (D-088). */
    record TransferRow(String playerName, String fromTeam, String toTeam) {
    }

    record NoteRow(int season, String teamShortName, String note, String source) {
    }
}
