package com.whatisyagu.team;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TeamController {

    private final TeamService service;

    TeamController(TeamService service) {
        this.service = service;
    }

    @GetMapping("/api/teams/{code}")
    TeamDetailResponse get(@PathVariable String code) {
        return service.get(code);
    }
}
