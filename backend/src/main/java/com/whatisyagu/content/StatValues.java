package com.whatisyagu.content;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 기록 값 읽기. 이닝은 "172 2/3"처럼 쓰여 있다 (1/3 = 아웃 1개). */
public final class StatValues {

    private static final Pattern INNINGS = Pattern.compile("^([0-9]+)(?: ([12])/3)?$");

    private StatValues() {
    }

    /** "172 2/3" → 172.667, "183" → 183.000. 형식이 맞지 않으면 IllegalArgumentException. */
    public static BigDecimal parseInnings(String text) {
        Matcher m = INNINGS.matcher(text.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("이닝 형식이 아니다: " + text);
        }
        BigDecimal whole = new BigDecimal(m.group(1));
        if (m.group(2) == null) {
            return whole.setScale(3);
        }
        BigDecimal third = new BigDecimal(m.group(2)).divide(BigDecimal.valueOf(3), 3, RoundingMode.HALF_UP);
        return whole.add(third);
    }

    /** 숫자면 그대로, 아니면 IllegalArgumentException. */
    public static BigDecimal parseDecimal(String text) {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("숫자가 아니다: " + text);
        }
    }
}
