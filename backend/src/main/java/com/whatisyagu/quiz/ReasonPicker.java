package com.whatisyagu.quiz;

import java.util.List;

/** 이유 문장이 여러 개일 때 하나를 고른다. 테스트에서 바꿔 끼운다. */
interface ReasonPicker {

    /** @param reasons 1개 이상 */
    String pick(List<String> reasons);
}
