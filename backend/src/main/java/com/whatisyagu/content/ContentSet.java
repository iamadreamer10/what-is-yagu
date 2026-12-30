package com.whatisyagu.content;

import com.whatisyagu.domain.DocKind;
import com.whatisyagu.domain.Emotion;
import com.whatisyagu.domain.PositionGroup;
import com.whatisyagu.domain.Roof;
import com.whatisyagu.domain.StatCategory;
import com.whatisyagu.domain.StatDirection;
import com.whatisyagu.domain.Who;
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
        List<TransferRow> transfers,
        List<CheerSongRow> cheerSongs,
        List<StadiumRow> stadiums,
        List<StatGuideRow> statGuides,
        List<StatNoteRow> statNotes,
        List<DocRow> docs,
        List<QuizQuestionRow> quiz) {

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

    /** 구장 사실. 개장 연도·좌석 수가 있으면 source 가 있다 (AC-F1-20, D-093). 좌표는 둘 다 있거나 둘 다 없다 (D-095). */
    record StadiumRow(String name, Integer openedYear, Integer capacity, Roof roof, String source,
            Double latitude, Double longitude) {
    }

    /** 기준표 한 구간 (D-098). maxValue 가 null 이면 끝이 없다. explanation 은 비어 있을 수 있다 (D-100). */
    record StatGuideRow(StatCategory stat, int basisSeason, StatDirection better, BigDecimal minValue,
            BigDecimal maxValue, int grade, String label, String explanation, List<String> termSlugs) {
    }

    /** 부문 설명 "어떻게 쌓이나" (D-098). */
    record StatNoteRow(StatCategory stat, int basisSeason, String note, List<String> termSlugs) {
    }

    /** 팀 대표 응원가 제목. 내가 고른다. source 는 비어 있을 수 있다 (D-092). */
    record CheerSongRow(String teamShortName, String title, String source) {
    }

    /**
     * 문서 하나 (spec 5장 Document). 영상·그림은 id(파일)와 제목(설명)이 둘 다 있거나 둘 다 없다.
     * related 는 모두 있는 slug 이다 (AC-F1-15, 20).
     */
    record DocRow(String slug, DocKind kind, String title, String definition, String explanation, String meme,
            String memeVideoId, String memeVideoTitle, boolean memeVideoVertical,
            String sceneVideoId, String sceneVideoTitle, boolean sceneVideoVertical, String diagram, String diagramAlt, List<Who> who, List<Emotion> emotions, List<String> related,
            List<StatCategory> statLinks, int displayOrder) {
    }

    /** 응원팀 질문 하나 (F2 명세 5장, 6.6). 번호는 목록 순서로 1부터 매긴다. color 는 색 질문인지다. */
    record QuizQuestionRow(String text, boolean color, List<QuizChoiceRow> choices) {
    }

    /** 선택지 하나. 질문마다 마지막은 프로그램이 붙인 "상관없어요"이고 scores 가 비어 있다. */
    record QuizChoiceRow(String text, List<QuizScoreRow> scores) {
    }

    /** 선택지에 어울리는 팀 하나. reasons 는 1개 이상이다. */
    record QuizScoreRow(String teamShortName, int score, List<String> reasons) {
    }
}
