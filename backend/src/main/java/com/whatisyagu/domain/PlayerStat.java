package com.whatisyagu.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "player_stat")
public class PlayerStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;

    /** 기록을 낼 때 팀. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(nullable = false)
    private int season;

    @Column(name = "as_of", nullable = false)
    private LocalDate asOf;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatCategory stat;

    /** 동률은 같은 숫자. */
    @Column(name = "stat_rank", nullable = false)
    private int rank;

    /** 계산·등급용 숫자. 이닝은 172 2/3 → 172.667. */
    @Column(name = "stat_value", nullable = false, precision = 7, scale = 3)
    private BigDecimal value;

    /** 화면 표기 그대로 (".371", "172 2/3"). */
    @Column(name = "value_text", nullable = false, length = 20)
    private String valueText;

    protected PlayerStat() {
    }

    public PlayerStat(Player player, Team team, int season, LocalDate asOf, StatCategory stat, int rank,
            BigDecimal value, String valueText) {
        this.player = player;
        this.team = team;
        this.season = season;
        this.asOf = asOf;
        this.stat = stat;
        this.rank = rank;
        this.value = value;
        this.valueText = valueText;
    }

    public Long getId() { return id; }
    public Player getPlayer() { return player; }
    public Team getTeam() { return team; }
    public int getSeason() { return season; }
    public LocalDate getAsOf() { return asOf; }
    public StatCategory getStat() { return stat; }
    public int getRank() { return rank; }
    public BigDecimal getValue() { return value; }
    public String getValueText() { return valueText; }
}
