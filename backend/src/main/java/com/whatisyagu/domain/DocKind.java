package com.whatisyagu.domain;

/** 문서 종류 (spec 5장 Document). 폴더 content/docs/basics → BASICS, content/docs/league → LEAGUE. */
public enum DocKind {
    BASICS("basics"),
    LEAGUE("league"),
    STAT_MORE("stat-more");

    private final String folder;

    DocKind(String folder) {
        this.folder = folder;
    }

    /** content/docs/ 아래 폴더 이름. */
    public String folder() {
        return folder;
    }
}
