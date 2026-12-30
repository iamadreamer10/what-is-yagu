package com.whatisyagu.content;

import com.whatisyagu.content.ContentSet.CheerSongRow;
import com.whatisyagu.content.ContentSet.DocRow;
import com.whatisyagu.content.ContentSet.FeaturedRow;
import com.whatisyagu.content.ContentSet.NoteRow;
import com.whatisyagu.content.ContentSet.QuizChoiceRow;
import com.whatisyagu.content.ContentSet.QuizQuestionRow;
import com.whatisyagu.content.ContentSet.QuizScoreRow;
import com.whatisyagu.content.ContentSet.StadiumRow;
import com.whatisyagu.content.ContentSet.StandingRow;
import com.whatisyagu.content.ContentSet.StatGuideRow;
import com.whatisyagu.content.ContentSet.StatNoteRow;
import com.whatisyagu.content.ContentSet.StatRow;
import com.whatisyagu.content.ContentSet.TeamRow;
import com.whatisyagu.content.ContentSet.WinnerRow;
import com.whatisyagu.domain.Document;
import com.whatisyagu.domain.DocumentTag;
import com.whatisyagu.domain.FeaturedPlayer;
import com.whatisyagu.domain.KoreanSeriesWinner;
import com.whatisyagu.domain.Player;
import com.whatisyagu.domain.PlayerStat;
import com.whatisyagu.domain.QuizChoice;
import com.whatisyagu.domain.QuizChoiceScore;
import com.whatisyagu.domain.QuizQuestion;
import com.whatisyagu.domain.Stadium;
import com.whatisyagu.domain.StatGuide;
import com.whatisyagu.domain.StatNote;
import com.whatisyagu.domain.Team;
import com.whatisyagu.domain.TeamNote;
import com.whatisyagu.domain.TeamStanding;
import jakarta.persistence.EntityManager;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * content/ 를 읽어 콘텐츠 표를 통째로 바꾼다 (D-068).
 * 먼저 전부 읽고 검사한 다음에, 한 트랜잭션에서 지우고 넣는다.
 * 어느 단계든 실패하면 이전 표가 그대로 남는다 (AC-F1-21).
 */
@Service
public class ContentImportService {

    private static final Logger log = LoggerFactory.getLogger(ContentImportService.class);

    private final EntityManager em;

    public ContentImportService(EntityManager em) {
        this.em = em;
    }

    @Transactional
    public void importFrom(Path contentDir) {
        ContentSet set = ContentParser.parse(contentDir);
        deleteAll();
        persist(set);
        log.info("콘텐츠 적재 완료: 팀 {}, 우승 {}, 순위 {}, 선수 기록 {}, 대표 선수 {}, 특이사항 {}, 기준표 구간 {}, 부문 설명 {}, 문서 {}, 응원팀 질문 {} ({})",
                set.teams().size(),
                set.winners().size(), set.standings().size(), set.stats().size(),
                set.featured().size(), set.notes().size(), set.statGuides().size(), set.statNotes().size(),
                set.docs().size(), set.quiz().size(),
                contentDir.toAbsolutePath());
    }

    /** 가리키는 쪽(자식) 표부터 지운다. */
    private void deleteAll() {
        // 꼬리표는 문서에 딸린 표라 JPQL 일괄 삭제가 지우지 않는다. 먼저 지운다
        em.createNativeQuery("delete from document_tag").executeUpdate();
        em.createQuery("delete from Document").executeUpdate();
        em.createQuery("delete from QuizChoiceScore").executeUpdate();
        em.createQuery("delete from QuizChoice").executeUpdate();
        em.createQuery("delete from QuizQuestion").executeUpdate();
        em.createQuery("delete from StatGuide").executeUpdate();
        em.createQuery("delete from StatNote").executeUpdate();
        em.createQuery("delete from FeaturedPlayer").executeUpdate();
        em.createQuery("delete from TeamNote").executeUpdate();
        em.createQuery("delete from PlayerStat").executeUpdate();
        em.createQuery("delete from Player").executeUpdate();
        em.createQuery("delete from TeamStanding").executeUpdate();
        em.createQuery("delete from KoreanSeriesWinner").executeUpdate();
        em.createQuery("delete from Team").executeUpdate();
        em.createQuery("delete from Stadium").executeUpdate();
        em.flush();
        em.clear();
    }

    private void persist(ContentSet set) {
        Map<String, Stadium> stadiums = new LinkedHashMap<>();
        Map<String, Team> teams = new HashMap<>();
        for (TeamRow row : set.teams()) {
            // 같은 구장을 쓰는 팀(LG·두산)은 구장 하나를 같이 가리킨다 (AC-F1-07)
            Stadium stadium = stadiums.get(row.stadiumName());
            if (stadium == null) {
                stadium = new Stadium(row.stadiumName(), row.stadiumNote());
                em.persist(stadium);
                stadiums.put(row.stadiumName(), stadium);
            }
            Team team = new Team(row.code(), row.shortName(), row.fullName(), row.city(), stadium,
                    row.mainColor(), row.officialSiteUrl());
            em.persist(team);
            teams.put(row.shortName(), team);
        }

        for (WinnerRow row : set.winners()) {
            Team team = row.teamShortName() == null ? null : teams.get(row.teamShortName());
            em.persist(new KoreanSeriesWinner(row.year(), team, row.winnerNameThen(), row.note()));
        }

        for (StandingRow row : set.standings()) {
            em.persist(new TeamStanding(teams.get(row.teamShortName()), row.season(), row.asOf(), row.rank(),
                    row.games(), row.wins(), row.losses(), row.draws(), row.winPct(), row.gamesBehind(),
                    row.streak(), row.teamAvg(), row.teamEra()));
        }

        // 선수는 (이름, 지금 팀)으로 하나만 둔다. 기록의 팀은 당시 팀이고, 옮긴 선수의 지금 팀은 이적을 따른다 (D-088)
        Map<String, String> movedTo = new HashMap<>();
        set.transfers().forEach(t -> movedTo.put(t.playerName() + "|" + t.fromTeam(), t.toTeam()));
        Map<String, Player> players = new HashMap<>();
        for (StatRow row : set.stats()) {
            String currentTeam = movedTo.getOrDefault(row.playerName() + "|" + row.teamShortName(), row.teamShortName());
            String key = row.playerName() + "|" + currentTeam;
            Player player = players.get(key);
            if (player == null) {
                player = new Player(row.playerName(), teams.get(currentTeam), row.stat().group());
                em.persist(player);
                players.put(key, player);
            }
            em.persist(new PlayerStat(player, teams.get(row.teamShortName()), row.season(), row.asOf(),
                    row.stat(), row.rank(), row.value(), row.valueText()));
        }

        for (FeaturedRow row : set.featured()) {
            Team team = teams.get(row.teamShortName());
            String key = row.playerName() + "|" + row.teamShortName();
            Player player = players.get(key);
            if (player == null) {
                player = new Player(row.playerName(), team, row.group());
                em.persist(player);
                players.put(key, player);
            }
            em.persist(new FeaturedPlayer(row.season(), team, player, row.displayOrder(), row.fact(), row.source()));
        }

        for (NoteRow row : set.notes()) {
            em.persist(new TeamNote(row.season(), teams.get(row.teamShortName()), row.note(), row.source()));
        }

        for (StadiumRow row : set.stadiums()) {
            stadiums.get(row.name()).setFacts(row.openedYear(), row.capacity(), row.roof(), row.source(),
                    row.latitude(), row.longitude());
        }

        for (CheerSongRow row : set.cheerSongs()) {
            teams.get(row.teamShortName()).setCheerSongTitle(row.title());
        }

        for (StatGuideRow row : set.statGuides()) {
            em.persist(new StatGuide(row.stat(), row.basisSeason(), row.better(), row.minValue(), row.maxValue(),
                    row.grade(), row.label(), row.explanation(), row.termSlugs().toArray(String[]::new)));
        }

        for (StatNoteRow row : set.statNotes()) {
            em.persist(new StatNote(row.stat(), row.basisSeason(), row.note(), row.termSlugs().toArray(String[]::new)));
        }

        for (DocRow row : set.docs()) {
            List<DocumentTag> tags = new ArrayList<>();
            row.who().forEach(w -> tags.add(DocumentTag.who(w)));
            row.emotions().forEach(e -> tags.add(DocumentTag.emotion(e)));
            Document doc = new Document(row.slug(), row.kind(), row.title(), row.definition(), row.explanation(),
                    row.meme(), row.displayOrder(), tags);
            doc.setMemeVideo(row.memeVideoId(), row.memeVideoTitle(), row.memeVideoVertical());
            doc.setSceneVideo(row.sceneVideoId(), row.sceneVideoTitle(), row.sceneVideoVertical());
            doc.setDiagram(row.diagram(), row.diagramAlt());
            doc.setLinks(row.related().toArray(String[]::new),
                    row.statLinks().stream().map(s -> s.code()).toArray(String[]::new));
            em.persist(doc);
        }

        persistQuiz(set.quiz(), teams);
    }

    /** 번호는 파일에 적은 순서로 1부터 매긴다 (F2 명세 5장). */
    private void persistQuiz(List<QuizQuestionRow> rows, Map<String, Team> teams) {
        int questionNo = 0;
        for (QuizQuestionRow row : rows) {
            QuizQuestion question = new QuizQuestion(++questionNo, row.text(), row.color());
            em.persist(question);
            int choiceNo = 0;
            for (QuizChoiceRow choiceRow : row.choices()) {
                QuizChoice choice = new QuizChoice(question, ++choiceNo, choiceRow.text());
                em.persist(choice);
                for (QuizScoreRow score : choiceRow.scores()) {
                    em.persist(new QuizChoiceScore(choice, teams.get(score.teamShortName()), score.score(),
                            score.reasons().toArray(String[]::new)));
                }
            }
        }
    }
}
