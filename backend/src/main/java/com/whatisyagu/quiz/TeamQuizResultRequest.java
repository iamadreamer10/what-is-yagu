package com.whatisyagu.quiz;

import java.util.List;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

/** `POST /api/team-quiz/result` 요청 (api.yaml TeamQuizResultRequest). 빠진 값은 null 로 들어오고 Quiz.pick 이 거른다. */
record TeamQuizResultRequest(List<Answer> answers) {

    record Answer(
            @JsonDeserialize(using = IntegerOnly.class) Integer questionNo,
            @JsonDeserialize(using = IntegerOnly.class) Integer choiceNo) {
    }

    /**
     * 정수만 받는다. 기본 설정은 1.5를 1로, "1"을 1로 바꿔 받는다.
     * 앱 전체 설정을 바꾸지 않으려고 이 두 칸에만 쓴다.
     */
    static class IntegerOnly extends ValueDeserializer<Integer> {

        @Override
        public Integer deserialize(JsonParser p, DeserializationContext ctxt) {
            if (p.currentToken() != JsonToken.VALUE_NUMBER_INT) {
                return ctxt.reportInputMismatch(Integer.class, "정수가 아니다");
            }
            return p.getIntValue(); // int 를 넘으면 예외가 되어 400이다
        }
    }
}
