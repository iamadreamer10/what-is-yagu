package com.whatisyagu.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * 기록 기준표의 한 구간 (D-048, D-098). 등급 부문(타율·홈런·도루·평균자책점)만 있다.
 * 구간은 min 포함, max 미포함. max 가 null 이면 끝이 없다.
 */
@Entity
@Table(name = "stat_guide")
public class StatGuide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatCategory stat;

    @Column(name = "basis_season", nullable = false)
    private int basisSeason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 4)
    private StatDirection better;

    @Column(name = "min_value", nullable = false, precision = 7, scale = 3)
    private BigDecimal minValue;

    @Column(name = "max_value", precision = 7, scale = 3)
    private BigDecimal maxValue;

    /** 1이 가장 높은 등급. */
    @Column(nullable = false)
    private int grade;

    @Column(nullable = false, length = 50)
    private String label;

    /** 짧은 풀이. 한 줄로 뜻이 안 통할 때만 쓴다 (D-100). */
    @Column(length = 300)
    private String explanation;

    /** 관련 용어 문서 slug. 문서가 없으면 화면에서 숨긴다 (D-097). */
    @Column(name = "term_slugs", columnDefinition = "text[]")
    private String[] termSlugs;

    protected StatGuide() {
    }

    public StatGuide(StatCategory stat, int basisSeason, StatDirection better, BigDecimal minValue,
            BigDecimal maxValue, int grade, String label, String explanation, String[] termSlugs) {
        this.stat = stat;
        this.basisSeason = basisSeason;
        this.better = better;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.grade = grade;
        this.label = label;
        this.explanation = explanation;
        this.termSlugs = termSlugs;
    }

    public StatCategory getStat() { return stat; }
    public int getBasisSeason() { return basisSeason; }
    public StatDirection getBetter() { return better; }
    public BigDecimal getMinValue() { return minValue; }
    public BigDecimal getMaxValue() { return maxValue; }
    public int getGrade() { return grade; }
    public String getLabel() { return label; }
    public String getExplanation() { return explanation; }
    public String[] getTermSlugs() { return termSlugs; }
}
