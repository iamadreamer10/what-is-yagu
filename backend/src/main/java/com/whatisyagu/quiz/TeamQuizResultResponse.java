package com.whatisyagu.quiz;

import com.whatisyagu.record.TeamSummary;
import com.whatisyagu.team.TeamDetailResponse.CheerSong;
import java.util.List;

/** `POST /api/team-quiz/result` 응답 (api.yaml TeamQuizResultResponse). 앞선 팀부터 0~3개. 점수는 담지 않는다 (AC-F2-09). */
record TeamQuizResultResponse(List<MatchedTeam> teams) {

    record MatchedTeam(TeamSummary team, String reason, CheerSong cheerSong) {
    }
}
