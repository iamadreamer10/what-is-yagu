package com.whatisyagu.record;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaderboards")
class LeaderboardController {

    private final LeaderboardService service;

    LeaderboardController(LeaderboardService service) {
        this.service = service;
    }

    @GetMapping("/{stat}")
    LeaderboardResponse get(@PathVariable String stat, @RequestParam(required = false) Integer season) {
        return service.get(stat, season);
    }
}
