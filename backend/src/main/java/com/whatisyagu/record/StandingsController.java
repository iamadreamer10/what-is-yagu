package com.whatisyagu.record;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class StandingsController {

    private final StandingsService service;

    StandingsController(StandingsService service) {
        this.service = service;
    }

    @GetMapping("/api/standings")
    StandingsResponse get(@RequestParam(required = false) Integer season) {
        return service.get(season);
    }
}
