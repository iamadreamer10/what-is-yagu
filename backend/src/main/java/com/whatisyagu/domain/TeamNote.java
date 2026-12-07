package com.whatisyagu.domain;

import jakarta.persistence.*;

/** 팀 특이사항 한 줄 (D-087). */
@Entity
@Table(name = "team_note")
public class TeamNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int season;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(nullable = false, length = 200)
    private String note;

    /** 확인한 곳. API로 내보내지 않는다. */
    @Column(nullable = false, length = 300)
    private String source;

    protected TeamNote() {
    }

    public TeamNote(int season, Team team, String note, String source) {
        this.season = season;
        this.team = team;
        this.note = note;
        this.source = source;
    }

    public int getSeason() { return season; }
    public String getNote() { return note; }
}
