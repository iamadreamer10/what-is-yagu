package com.whatisyagu.domain;

import jakarta.persistence.*;

/** 팀마다 내가 고른 대표 선수 3명 (D-087). */
@Entity
@Table(name = "featured_player",
        uniqueConstraints = @UniqueConstraint(columnNames = {"season", "team_id", "player_id"}))
public class FeaturedPlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 고른 해. */
    @Column(nullable = false)
    private int season;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;

    /** 원자료에 적은 순서. */
    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    /** 화면에 보이는 사실 한 줄. */
    @Column(nullable = false, length = 100)
    private String fact;

    /** 확인한 곳. API로 내보내지 않는다. */
    @Column(nullable = false, length = 300)
    private String source;

    protected FeaturedPlayer() {
    }

    public FeaturedPlayer(int season, Team team, Player player, int displayOrder, String fact, String source) {
        this.season = season;
        this.team = team;
        this.player = player;
        this.displayOrder = displayOrder;
        this.fact = fact;
        this.source = source;
    }

    public int getSeason() { return season; }
    public Player getPlayer() { return player; }
    public String getFact() { return fact; }
}
