package com.whatisyagu.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/** 문서 꼬리표 한 개 (spec 5장 DocumentTag). value 는 Who 나 Emotion 의 이름이다. */
@Embeddable
public class DocumentTag {

    public enum TagType { WHO, EMOTION }

    @Enumerated(EnumType.STRING)
    @Column(name = "tag_type", nullable = false, length = 10)
    private TagType tagType;

    @Column(nullable = false, length = 20)
    private String value;

    protected DocumentTag() {
    }

    private DocumentTag(TagType tagType, String value) {
        this.tagType = tagType;
        this.value = value;
    }

    public static DocumentTag who(Who who) {
        return new DocumentTag(TagType.WHO, who.name());
    }

    public static DocumentTag emotion(Emotion emotion) {
        return new DocumentTag(TagType.EMOTION, emotion.name());
    }

    public TagType getTagType() { return tagType; }
    public String getValue() { return value; }
}
