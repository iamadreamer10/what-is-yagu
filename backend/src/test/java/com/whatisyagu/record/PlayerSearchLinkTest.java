package com.whatisyagu.record;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** L1 단위. */
@Tag("F1")
class PlayerSearchLinkTest {

    @Test
    void AC_F1_11_선수_링크는_이름과_팀_정식_이름으로_만든_네이버_검색이다() {
        String url = PlayerSearchLink.of("김도영", "KIA 타이거즈");

        assertThat(url).startsWith("https://search.naver.com/search.naver?query=");
        // 공백은 +, 한글은 퍼센트 인코딩
        assertThat(url).isEqualTo("https://search.naver.com/search.naver?query="
                + "%EA%B9%80%EB%8F%84%EC%98%81+KIA+%ED%83%80%EC%9D%B4%EA%B1%B0%EC%A6%88");
    }
}
