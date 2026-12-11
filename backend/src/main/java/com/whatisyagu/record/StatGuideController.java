package com.whatisyagu.record;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class StatGuideController {

    private final StatGuideService service;

    StatGuideController(StatGuideService service) {
        this.service = service;
    }

    @GetMapping("/api/stat-guides")
    StatGuidesResponse get() {
        return service.get();
    }
}
