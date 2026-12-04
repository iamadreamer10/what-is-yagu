package com.whatisyagu.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "korean_series_winner")
public class KoreanSeriesWinner {

    @Id
    @Column(name = "year")
    private int year;

    /** 지금 구단. 이어받은 구단이 없으면(현대) 비어 있다 (D-060). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(name = "winner_name_then", nullable = false, length = 50)
    private String winnerNameThen;

    @Column(length = 300)
    private String note;

    protected KoreanSeriesWinner() {
    }

    public KoreanSeriesWinner(int year, Team team, String winnerNameThen, String note) {
        this.year = year;
        this.team = team;
        this.winnerNameThen = winnerNameThen;
        this.note = note;
    }

    public int getYear() { return year; }
    public Team getTeam() { return team; }
    public String getWinnerNameThen() { return winnerNameThen; }
    public String getNote() { return note; }
}
