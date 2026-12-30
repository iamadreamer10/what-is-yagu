package com.whatisyagu.quiz;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Component;

/** 부를 때마다 고르게 하나를 뽑는다. */
@Component
class RandomReasonPicker implements ReasonPicker {

    @Override
    public String pick(List<String> reasons) {
        return reasons.get(ThreadLocalRandom.current().nextInt(reasons.size()));
    }
}
