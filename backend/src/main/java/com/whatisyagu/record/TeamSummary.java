package com.whatisyagu.record;

/** API 응답에서 팀을 가리키는 짧은 정보 (api.yaml TeamSummary). */
public record TeamSummary(String code, String shortName, String fullName, String mainColor) {
}
