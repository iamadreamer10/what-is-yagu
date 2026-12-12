package com.whatisyagu.doc;

import com.whatisyagu.domain.DocKind;
import com.whatisyagu.domain.Who;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 야구 기본·리그 운영 문서 (api.yaml DOC). 없는 kind·who 값은 400 (GlobalExceptionHandler). */
@RestController
class DocController {

    private final DocService service;

    DocController(DocService service) {
        this.service = service;
    }

    @GetMapping("/api/docs")
    DocListResponse list(@RequestParam(required = false) DocKind kind, @RequestParam(required = false) Who who) {
        return service.list(kind, who);
    }

    @GetMapping("/api/docs/{slug}")
    DocDetailResponse get(@PathVariable String slug) {
        return service.get(slug);
    }
}
