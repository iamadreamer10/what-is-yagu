package com.whatisyagu.domain;

import jakarta.persistence.*;

/** 기록에 나오는 선수. 자연 키는 이름 + 지금 팀이다 (spec 5장). */
@Entity
@Table(name = "player", uniqueConstraints = @UniqueConstraint(columnNames = {"name", "team_id"}))
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String name;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(name = "position_group", nullable = false, length = 10)
    private PositionGroup positionGroup;

    protected Player() {
    }

    public Player(String name, Team team, PositionGroup positionGroup) {
        this.name = name;
        this.team = team;
        this.positionGroup = positionGroup;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Team getTeam() { return team; }
    public PositionGroup getPositionGroup() { return positionGroup; }
}
