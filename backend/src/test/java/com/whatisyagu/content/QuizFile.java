package com.whatisyagu.content;

import java.nio.file.Path;
import java.util.List;

/** content/ 의 응원팀 알맹이를 앱과 같은 코드로 읽고 검사한다. DB는 쓰지 않는다. 쏠림 검사(F2 명세 6.4)에 쓴다. */
public record QuizFile(List<String> teamOrder, List<Question> questions) {

    public record Question(String text, boolean color, List<Choice> choices) {
    }

    /** 질문마다 마지막은 "상관없어요"이고 scores 가 비어 있다. */
    public record Choice(String text, List<Score> scores) {
    }

    /** team 은 teams.csv 의 짧은 이름. */
    public record Score(String team, int score, List<String> reasons) {
    }

    /** 틀린 곳이 있으면 ContentFormatException 이 모두 모아 알려 준다. */
    public static QuizFile read(Path contentDir) {
        ContentSet set = ContentParser.parse(contentDir);
        return new QuizFile(
                set.teams().stream().map(ContentSet.TeamRow::shortName).toList(),
                set.quiz().stream().map(q -> new Question(q.text(), q.color(), q.choices().stream()
                        .map(c -> new Choice(c.text(), c.scores().stream()
                                .map(s -> new Score(s.teamShortName(), s.score(), s.reasons())).toList()))
                        .toList())).toList());
    }
}
