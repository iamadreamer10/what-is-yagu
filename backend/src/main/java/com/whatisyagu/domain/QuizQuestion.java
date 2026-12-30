package com.whatisyagu.domain;

import jakarta.persistence.*;

/** 응원팀 질문 (F2 명세 5장, D-136). */
@Entity
@Table(name = "quiz_question")
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 자연 키이자 화면 순서. 파일에 적은 순서로 1부터 매긴다. */
    @Column(name = "question_no", nullable = false, unique = true)
    private int questionNo;

    @Column(nullable = false, length = 100)
    private String text;

    /** 색 질문인지. API로 내보내지 않는다. */
    @Column(name = "is_color", nullable = false)
    private boolean color;

    protected QuizQuestion() {
    }

    public QuizQuestion(int questionNo, String text, boolean color) {
        this.questionNo = questionNo;
        this.text = text;
        this.color = color;
    }

    public Long getId() { return id; }
    public int getQuestionNo() { return questionNo; }
    public String getText() { return text; }
    public boolean isColor() { return color; }
}
