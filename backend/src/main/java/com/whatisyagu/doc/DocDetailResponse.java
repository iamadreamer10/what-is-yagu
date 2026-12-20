package com.whatisyagu.doc;

import com.whatisyagu.domain.DocKind;
import com.whatisyagu.domain.Emotion;
import com.whatisyagu.domain.Who;
import java.util.List;

/** GET /api/docs/{slug} (api.yaml DocDetail). 밈·영상·그림은 없으면 null (AC-F1-14). */
record DocDetailResponse(String slug, String title, DocKind kind, String definition, String explanation,
        String meme, Video memeVideo, Video sceneVideo, Diagram diagram, List<Who> who, List<Emotion> emotions,
        List<Related> related, List<StatLink> statLinks) {

    /** vertical 은 세로 영상(쇼츠). 화면이 칸 비율을 고른다 (D-127). */
    record Video(String videoId, String title, boolean vertical) {
    }

    record Diagram(String url, String alt) {
    }

    record Related(String slug, String title) {
    }

    record StatLink(String stat, String label) {
    }
}
