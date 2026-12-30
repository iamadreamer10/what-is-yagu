package com.whatisyagu.domain;

import jakarta.persistence.*;

/** 응원팀 질문의 선택지 (F2 명세 5장). 질문마다 마지막은 "상관없어요"다. */
@Entity
@Table(name = "quiz_choice", uniqueConstraints = @UniqueConstraint(columnNames = {"question_id", "choice_no"}))
public class QuizChoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private QuizQuestion question;

    /** 질문 안에서의 화면 순서. 적은 순서로 1부터 매긴다. */
    @Column(name = "choice_no", nullable = false)
    private int choiceNo;

    @Column(nullable = false, length = 50)
    private String text;

    protected QuizChoice() {
    }

    public QuizChoice(QuizQuestion question, int choiceNo, String text) {
        this.question = question;
        this.choiceNo = choiceNo;
        this.text = text;
    }

    public Long getId() { return id; }
    public QuizQuestion getQuestion() { return question; }
    public int getChoiceNo() { return choiceNo; }
    public String getText() { return text; }
}
