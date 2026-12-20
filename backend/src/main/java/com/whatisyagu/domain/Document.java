package com.whatisyagu.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 야구 기본·리그 운영 문서 (spec 5장 Document). content/docs/ 의 Markdown 하나가 한 줄이다.
 * 정의·풀이·밈은 Markdown 글 그대로 둔다. 화면이 굵게·목록을 그린다.
 */
@Entity
@Table(name = "document")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private DocKind kind;

    @Column(nullable = false, length = 60)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String definition;

    @Column(nullable = false, columnDefinition = "text")
    private String explanation;

    /** 없으면 화면에서 숨긴다 (AC-F1-14). */
    @Column(columnDefinition = "text")
    private String meme;

    /** 밈 영상. meme 이 있을 때만 있다 (D-107). */
    @Column(name = "meme_video_id", length = 20)
    private String memeVideoId;

    @Column(name = "meme_video_title", length = 100)
    private String memeVideoTitle;

    /** 세로 영상(쇼츠). 이미 있는 줄에도 칸이 더해지도록 기본값을 둔다 (D-127). */
    @Column(name = "meme_video_vertical", nullable = false, columnDefinition = "boolean default false")
    private boolean memeVideoVertical;

    /** 실제 경기 장면 영상 (D-108). */
    @Column(name = "scene_video_id", length = 20)
    private String sceneVideoId;

    @Column(name = "scene_video_title", length = 150)
    private String sceneVideoTitle;

    @Column(name = "scene_video_vertical", nullable = false, columnDefinition = "boolean default false")
    private boolean sceneVideoVertical;

    /** content/images/ 의 그림 파일 이름 (D-115). */
    @Column(length = 100)
    private String diagram;

    @Column(name = "diagram_alt", length = 200)
    private String diagramAlt;

    /** 관련 문서 slug. 적재 때 모두 있는지 검사했다 (AC-F1-15, 20). */
    @Column(name = "related_slugs", columnDefinition = "text[]")
    private String[] relatedSlugs;

    /** 기록 읽는 법 부문 코드 (D-116). */
    @Column(name = "stat_links", columnDefinition = "text[]")
    private String[] statLinks;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @ElementCollection
    @CollectionTable(name = "document_tag", joinColumns = @JoinColumn(name = "document_id"))
    private List<DocumentTag> tags = new ArrayList<>();

    protected Document() {
    }

    public Document(String slug, DocKind kind, String title, String definition, String explanation, String meme,
            int displayOrder, List<DocumentTag> tags) {
        this.slug = slug;
        this.kind = kind;
        this.title = title;
        this.definition = definition;
        this.explanation = explanation;
        this.meme = meme;
        this.displayOrder = displayOrder;
        this.tags = new ArrayList<>(tags);
    }

    public void setMemeVideo(String videoId, String title, boolean vertical) {
        this.memeVideoId = videoId;
        this.memeVideoTitle = title;
        this.memeVideoVertical = vertical;
    }

    public void setSceneVideo(String videoId, String title, boolean vertical) {
        this.sceneVideoId = videoId;
        this.sceneVideoTitle = title;
        this.sceneVideoVertical = vertical;
    }

    public void setDiagram(String diagram, String alt) {
        this.diagram = diagram;
        this.diagramAlt = alt;
    }

    public void setLinks(String[] relatedSlugs, String[] statLinks) {
        this.relatedSlugs = relatedSlugs;
        this.statLinks = statLinks;
    }

    public List<Who> getWho() {
        return tags.stream().filter(t -> t.getTagType() == DocumentTag.TagType.WHO)
                .map(t -> Who.valueOf(t.getValue())).toList();
    }

    public List<Emotion> getEmotions() {
        return tags.stream().filter(t -> t.getTagType() == DocumentTag.TagType.EMOTION)
                .map(t -> Emotion.valueOf(t.getValue())).toList();
    }

    public String getSlug() { return slug; }
    public DocKind getKind() { return kind; }
    public String getTitle() { return title; }
    public String getDefinition() { return definition; }
    public String getExplanation() { return explanation; }
    public String getMeme() { return meme; }
    public String getMemeVideoId() { return memeVideoId; }
    public String getMemeVideoTitle() { return memeVideoTitle; }
    public boolean isMemeVideoVertical() { return memeVideoVertical; }
    public String getSceneVideoId() { return sceneVideoId; }
    public String getSceneVideoTitle() { return sceneVideoTitle; }
    public boolean isSceneVideoVertical() { return sceneVideoVertical; }
    public String getDiagram() { return diagram; }
    public String getDiagramAlt() { return diagramAlt; }
    public String[] getRelatedSlugs() { return relatedSlugs; }
    public String[] getStatLinks() { return statLinks; }
    public int getDisplayOrder() { return displayOrder; }
}
