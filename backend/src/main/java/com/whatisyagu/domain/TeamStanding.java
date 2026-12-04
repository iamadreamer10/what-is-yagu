package com.whatisyagu.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "team_standing")
public class TeamStanding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(nullable = false)
    private int season;

    @Column(name = "as_of", nullable = false)
    private LocalDate asOf;

    /** 정규시즌 승률 순 (D-058). */
    @Column(name = "standing_rank", nullable = false)
    private int rank;

    @Column(nullable = false)
    private int games;
    @Column(nullable = false)
    private int wins;
    @Column(nullable = false)
    private int losses;
    @Column(nullable = false)
    private int draws;

    @Column(name = "win_pct", nullable = false, precision = 4, scale = 3)
    private BigDecimal winPct;

    @Column(name = "games_behind", nullable = false, precision = 4, scale = 1)
    private BigDecimal gamesBehind;

    @Column(nullable = false, length = 10)
    private String streak;

    @Column(name = "team_avg", nullable = false, precision = 4, scale = 3)
    private BigDecimal teamAvg;

    @Column(name = "team_era", nullable = false, precision = 4, scale = 2)
    private BigDecimal teamEra;

    protected TeamStanding() {
    }

    public TeamStanding(Team team, int season, LocalDate asOf, int rank, int games, int wins, int losses,
            int draws, BigDecimal winPct, BigDecimal gamesBehind, String streak, BigDecimal teamAvg,
            BigDecimal teamEra) {
        this.team = team;
        this.season = season;
        this.asOf = asOf;
        this.rank = rank;
        this.games = games;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
        this.winPct = winPct;
        this.gamesBehind = gamesBehind;
        this.streak = streak;
        this.teamAvg = teamAvg;
        this.teamEra = teamEra;
    }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public int getSeason() { return season; }
    public LocalDate getAsOf() { return asOf; }
    public int getRank() { return rank; }
    public int getGames() { return games; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getDraws() { return draws; }
    public BigDecimal getWinPct() { return winPct; }
    public BigDecimal getGamesBehind() { return gamesBehind; }
    public String getStreak() { return streak; }
    public BigDecimal getTeamAvg() { return teamAvg; }
    public BigDecimal getTeamEra() { return teamEra; }
}
