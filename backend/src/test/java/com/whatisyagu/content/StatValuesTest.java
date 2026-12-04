package com.whatisyagu.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** L1 단위: 기록 값 읽기. */
@Tag("F1")
class StatValuesTest {

    @Test
    void AC_F1_10_이닝_172_2_3은_172_667이다() {
        assertThat(StatValues.parseInnings("172 2/3")).isEqualByComparingTo(new BigDecimal("172.667"));
    }

    @Test
    void AC_F1_10_이닝_169_1_3은_169_333이다() {
        assertThat(StatValues.parseInnings("169 1/3")).isEqualByComparingTo(new BigDecimal("169.333"));
    }

    @Test
    void AC_F1_10_정수_이닝은_그대로_읽는다() {
        assertThat(StatValues.parseInnings("183")).isEqualByComparingTo(new BigDecimal("183"));
    }

    @Test
    void AC_F1_10_이닝_형식이_아니면_실패한다() {
        assertThatThrownBy(() -> StatValues.parseInnings("172 3/3")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StatValues.parseInnings("abc")).isInstanceOf(IllegalArgumentException.class);
    }
}
