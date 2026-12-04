package com.whatisyagu.content;

import java.util.List;

/** content/ 의 원자료가 틀렸을 때. 문제를 모아서 한 번에 알려 준다. */
public class ContentFormatException extends RuntimeException {

    private final List<String> problems;

    public ContentFormatException(List<String> problems) {
        super("콘텐츠 검사 실패 (" + problems.size() + "건)\n - " + String.join("\n - ", problems));
        this.problems = List.copyOf(problems);
    }

    public List<String> problems() {
        return problems;
    }
}
