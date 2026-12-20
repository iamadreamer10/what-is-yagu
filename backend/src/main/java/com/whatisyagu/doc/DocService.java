package com.whatisyagu.doc;

import com.whatisyagu.common.ApiException;
import com.whatisyagu.domain.DocKind;
import com.whatisyagu.domain.Document;
import com.whatisyagu.domain.StatCategory;
import com.whatisyagu.domain.Who;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DocService {

    /** 그림은 content/images/ 를 /images/ 로 내보낸다 (D-115). */
    static final String IMAGE_PATH = "/images/";

    private final DocRepository docs;

    DocService(DocRepository docs) {
        this.docs = docs;
    }

    /** 종류·"누가"로 거른다. 둘 다 주면 둘 다 맞는 문서만. 순서는 종류, display_order (AC-F1-13). */
    @Transactional(readOnly = true)
    DocListResponse list(DocKind kind, Who who) {
        List<DocListResponse.DocSummary> result = docs.findAllBy().stream()
                .filter(d -> kind == null || d.getKind() == kind)
                .filter(d -> who == null || d.getWho().contains(who))
                .sorted(Comparator.comparing(Document::getKind).thenComparingInt(Document::getDisplayOrder))
                .map(d -> new DocListResponse.DocSummary(d.getSlug(), d.getTitle(), d.getKind(), d.getWho()))
                .toList();
        return new DocListResponse(result);
    }

    /** 관련 문서는 머리말 순서대로, 있는 문서만 (AC-F1-15). */
    @Transactional(readOnly = true)
    DocDetailResponse get(String slug) {
        Document d = docs.findBySlug(slug).orElseThrow(ApiException::notFound);
        List<String> relatedSlugs = list(d.getRelatedSlugs());
        Map<String, Document> found = docs.findBySlugIn(relatedSlugs).stream()
                .collect(Collectors.toMap(Document::getSlug, Function.identity()));
        List<DocDetailResponse.Related> related = relatedSlugs.stream()
                .filter(found::containsKey)
                .map(s -> new DocDetailResponse.Related(s, found.get(s).getTitle()))
                .toList();
        List<DocDetailResponse.StatLink> statLinks = list(d.getStatLinks()).stream()
                .flatMap(code -> StatCategory.fromCode(code).stream())
                .map(s -> new DocDetailResponse.StatLink(s.code(), s.koreanName()))
                .toList();
        return new DocDetailResponse(d.getSlug(), d.getTitle(), d.getKind(), d.getDefinition(), d.getExplanation(),
                d.getMeme(),
                video(d.getMemeVideoId(), d.getMemeVideoTitle(), d.isMemeVideoVertical()),
                video(d.getSceneVideoId(), d.getSceneVideoTitle(), d.isSceneVideoVertical()),
                d.getDiagram() == null ? null : new DocDetailResponse.Diagram(IMAGE_PATH + d.getDiagram(), d.getDiagramAlt()),
                d.getWho(), d.getEmotions(), related, statLinks);
    }

    private static DocDetailResponse.Video video(String id, String title, boolean vertical) {
        return id == null ? null : new DocDetailResponse.Video(id, title, vertical);
    }

    private static List<String> list(String[] values) {
        return values == null ? List.of() : Arrays.asList(values);
    }
}
