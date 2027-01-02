package com.whatisyagu.quiz;

import com.whatisyagu.domain.QuizChoice;
import com.whatisyagu.domain.QuizChoiceScore;
import com.whatisyagu.domain.QuizQuestion;
import com.whatisyagu.domain.Team;
import com.whatisyagu.quiz.Quiz.Picked;
import com.whatisyagu.quiz.TeamQuizResultResponse.MatchedTeam;
import com.whatisyagu.record.TeamSummary;
import com.whatisyagu.team.TeamDetailResponse.CheerSong;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 표를 읽어 계산에 넘기고 응답으로 바꾼다. 고른 답과 결과는 저장하지 않는다 (F2 명세 2번). */
@Service
class TeamQuizService {

    private final EntityManager em;
    private final ReasonWriter reasonWriter;

    TeamQuizService(EntityManager em, ReasonPicker reasonPicker) {
        this.em = em;
        this.reasonWriter = new ReasonWriter(reasonPicker);
    }

    @Transactional(readOnly = true)
    TeamQuizResponse questions() {
        return TeamQuizResponse.of(loadQuiz());
    }

    @Transactional(readOnly = true)
    TeamQuizResultResponse result(TeamQuizResultRequest request) {
        List<Picked> picked = loadQuiz().pick(request.answers());

        // 적재할 때 teams.csv 순서대로 넣으므로 id 순서가 파일 순서다 (F2 명세 5장)
        Map<String, Team> teams = new LinkedHashMap<>();
        em.createQuery("select t from Team t order by t.id", Team.class).getResultList()
                .forEach(t -> teams.put(t.getCode(), t));

        List<String> ranked = TeamRanking.rank(picked, List.copyOf(teams.keySet()));
        List<String> reasons = reasonWriter.write(picked, ranked);
        List<MatchedTeam> matched = new ArrayList<>();
        for (int i = 0; i < ranked.size(); i++) {
            Team team = teams.get(ranked.get(i));
            matched.add(new MatchedTeam(TeamSummary.of(team), reasons.get(i), CheerSong.of(team)));
        }
        return new TeamQuizResultResponse(matched);
    }

    private Quiz loadQuiz() {
        Map<Long, List<Quiz.TeamScore>> scores = em
                .createQuery("select s from QuizChoiceScore s join fetch s.team order by s.id", QuizChoiceScore.class)
                .getResultStream()
                .collect(Collectors.groupingBy(s -> s.getChoice().getId(), Collectors.mapping(
                        s -> new Quiz.TeamScore(s.getTeam().getCode(), s.getScore(), List.of(s.getReasons())),
                        Collectors.toList())));
        Map<Long, List<Quiz.Choice>> choices = em
                .createQuery("select c from QuizChoice c order by c.choiceNo", QuizChoice.class)
                .getResultStream()
                .collect(Collectors.groupingBy(c -> c.getQuestion().getId(), Collectors.mapping(
                        c -> new Quiz.Choice(c.getChoiceNo(), c.getText(), scores.getOrDefault(c.getId(), List.of())),
                        Collectors.toList())));
        return new Quiz(em.createQuery("select q from QuizQuestion q order by q.questionNo", QuizQuestion.class)
                .getResultStream()
                .map(q -> new Quiz.Question(q.getQuestionNo(), q.getText(), q.isColor(),
                        choices.getOrDefault(q.getId(), List.of())))
                .toList());
    }
}
