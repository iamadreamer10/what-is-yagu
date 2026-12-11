package com.whatisyagu.domain;

import jakarta.persistence.*;

/** 기록이 어떻게 쌓이는지 설명 (D-098). 부문마다 한 줄. */
@Entity
@Table(name = "stat_note")
public class StatNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10, unique = true)
    private StatCategory stat;

    @Column(name = "basis_season", nullable = false)
    private int basisSeason;

    @Column(nullable = false, length = 500)
    private String note;

    /** 설명에 나오는 기본 용어 slug (D-097, D-101). */
    @Column(name = "term_slugs", columnDefinition = "text[]")
    private String[] termSlugs;

    protected StatNote() {
    }

    public StatNote(StatCategory stat, int basisSeason, String note, String[] termSlugs) {
        this.stat = stat;
        this.basisSeason = basisSeason;
        this.note = note;
        this.termSlugs = termSlugs;
    }

    public StatCategory getStat() { return stat; }
    public int getBasisSeason() { return basisSeason; }
    public String getNote() { return note; }
    public String[] getTermSlugs() { return termSlugs; }
}
