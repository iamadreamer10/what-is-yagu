package com.whatisyagu.quiz;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TeamQuizController {

    private final TeamQuizService service;

    TeamQuizController(TeamQuizService service) {
        this.service = service;
    }

    @GetMapping("/api/team-quiz")
    TeamQuizResponse questions() {
        return service.questions();
    }

    /** 자원을 만들지 않으므로 201이 아니라 200이다. */
    @PostMapping("/api/team-quiz/result")
    TeamQuizResultResponse result(@RequestBody TeamQuizResultRequest request) {
        return service.result(request);
    }
}
