package com.whatisyagu.content;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 문서 Markdown 한 개를 머리말과 본문 칸으로 나눈다 (content/README.md). 뜻은 검사하지 않는다.
 * 머리말은 "키: 값" 줄과 "키: [a, b]" 목록만 쓴다. YAML 전체를 받지 않아서, 틀린 줄을 바로 알려 줄 수 있다.
 * 본문은 "## 제목" 칸으로 나누고, 칸 안의 HTML 주석(사람에게 남긴 메모)은 지운다.
 */
record MarkdownDoc(Map<String, String> frontMatter, Map<String, String> sections) {

    private static final Pattern COMMENT = Pattern.compile("<!--.*?-->", Pattern.DOTALL);

    static MarkdownDoc read(Path file, List<String> problems) {
        String where = file.getFileName().toString();
        String text;
        try {
            text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (IOException e) {
            problems.add(where + ": 읽을 수 없다 (" + e.getMessage() + ")");
            return null;
        }
        if (text.startsWith("﻿")) {
            text = text.substring(1);
        }
        if (!text.startsWith("---\n")) {
            problems.add(where + ": 첫 줄이 머리말 시작(---)이어야 한다");
            return null;
        }
        int end = text.indexOf("\n---\n", 3);
        if (end < 0) {
            problems.add(where + ": 머리말 끝(---)이 없다");
            return null;
        }
        Map<String, String> front = new LinkedHashMap<>();
        String[] lines = text.substring(4, end).split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.isBlank()) {
                continue;
            }
            int colon = line.indexOf(':');
            if (colon <= 0) {
                problems.add(where + " 머리말 " + (i + 2) + "번째 줄: \"키: 값\" 모양이 아니다 (" + line.trim() + ")");
                continue;
            }
            String key = line.substring(0, colon).trim();
            String value = line.substring(colon + 1).trim();
            if (front.put(key, value) != null) {
                problems.add(where + ": 머리말에 " + key + " 이(가) 두 번 있다");
            }
        }

        Map<String, String> sections = new LinkedHashMap<>();
        String heading = null;
        StringBuilder body = new StringBuilder();
        for (String line : text.substring(end + 5).split("\n", -1)) {
            if (line.startsWith("## ")) {
                put(sections, heading, body, where, problems);
                heading = line.substring(3).trim();
                body.setLength(0);
            } else {
                body.append(line).append('\n');
            }
        }
        put(sections, heading, body, where, problems);
        return new MarkdownDoc(front, sections);
    }

    private static void put(Map<String, String> sections, String heading, StringBuilder body, String where,
            List<String> problems) {
        String content = COMMENT.matcher(body).replaceAll("").strip();
        if (heading == null) {
            if (!content.isEmpty()) {
                problems.add(where + ": 첫 \"## \" 칸 앞에 글이 있다");
            }
            return;
        }
        if (sections.put(heading, content) != null) {
            problems.add(where + ": \"## " + heading + "\" 칸이 두 번 있다");
        }
    }

    /** "[a, b]" → [a, b], "[]" → []. 대괄호가 없으면 null. */
    static List<String> list(String value) {
        if (value == null || !value.startsWith("[") || !value.endsWith("]")) {
            return null;
        }
        String inner = value.substring(1, value.length() - 1).trim();
        if (inner.isEmpty()) {
            return List.of();
        }
        return new ArrayList<>(Stream.of(inner.split(",")).map(String::trim).toList());
    }
}
