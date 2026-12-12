package com.whatisyagu.doc;

import com.whatisyagu.domain.DocKind;
import com.whatisyagu.domain.Who;
import java.util.List;

/** GET /api/docs (api.yaml DocListResponse). 본문은 담지 않는다. */
record DocListResponse(List<DocSummary> docs) {

    record DocSummary(String slug, String title, DocKind kind, List<Who> who) {
    }
}
