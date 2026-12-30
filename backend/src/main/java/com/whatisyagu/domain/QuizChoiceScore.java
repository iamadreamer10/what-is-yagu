package com.whatisyagu.domain;

import jakarta.persistence.*;

/** 선택지에 어울리는 팀의 점수와 이유 문장 (F2 명세 5장). 줄이 없는 팀은 0점이다. */
@Entity
@Table(name = "quiz_choice_score", uniqueConstraints = @UniqueConstraint(columnNames = {"choice_id", "team_id"}))
public class QuizChoiceScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "choice_id")
    private QuizChoice choice;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    /** 1 이상. 어느 API로도 내보내지 않는다. */
    @Column(nullable = false)
    private int score;

    /** 이유 문장 1개 이상, 하나에 100자까지. */
    @Column(nullable = false, columnDefinition = "text[]")
    private String[] reasons;

    protected QuizChoiceScore() {
    }

    public QuizChoiceScore(QuizChoice choice, Team team, int score, String[] reasons) {
        this.choice = choice;
        this.team = team;
        this.score = score;
        this.reasons = reasons;
    }

    public Long getId() { return id; }
    public QuizChoice getChoice() { return choice; }
    public Team getTeam() { return team; }
    public int getScore() { return score; }
    public String[] getReasons() { return reasons; }
}
