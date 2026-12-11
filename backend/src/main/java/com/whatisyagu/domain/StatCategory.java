package com.whatisyagu.domain;

import java.util.Arrays;
import java.util.Optional;

/** 기록 부문. CSV에는 한글 이름으로 적혀 있다 (spec 5장 PlayerStat). */
public enum StatCategory {
    AVG("타율", PositionGroup.BATTER),
    HR("홈런", PositionGroup.BATTER),
    RBI("타점", PositionGroup.BATTER),
    R("득점", PositionGroup.BATTER),
    SB("도루", PositionGroup.BATTER),
    OBP("출루율", PositionGroup.BATTER),
    SLG("장타율", PositionGroup.BATTER),
    OPS("OPS", PositionGroup.BATTER),
    ERA("평균자책점", PositionGroup.PITCHER),
    W("승", PositionGroup.PITCHER),
    HLD("홀드", PositionGroup.PITCHER),
    SV("세이브", PositionGroup.PITCHER),
    SO("삼진", PositionGroup.PITCHER),
    IP("이닝", PositionGroup.PITCHER),
    WHIP("WHIP", PositionGroup.PITCHER);

    private final String koreanName;
    private final PositionGroup group;

    StatCategory(String koreanName, PositionGroup group) {
        this.koreanName = koreanName;
        this.group = group;
    }

    public PositionGroup group() {
        return group;
    }

    public String koreanName() {
        return koreanName;
    }

    /** 기준표 등급을 매기는 부문인가 (D-098). 나머지는 "어떻게 쌓이나" 설명만 있다. */
    public boolean graded() {
        return this == AVG || this == HR || this == SB || this == ERA;
    }

    /** API 주소에 쓰는 영문 소문자 이름 (hr, era …). */
    public String code() {
        return name().toLowerCase();
    }

    public static Optional<StatCategory> fromCode(String code) {
        return Arrays.stream(values()).filter(c -> c.code().equals(code)).findFirst();
    }

    public static Optional<StatCategory> fromKorean(String name) {
        return Arrays.stream(values()).filter(c -> c.koreanName.equals(name)).findFirst();
    }
}
