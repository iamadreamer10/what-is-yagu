package com.whatisyagu.quiz;

import com.whatisyagu.quiz.Quiz.Picked;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 고른 답으로 보여 줄 팀과 순서를 정한다 (F2 명세 6.2). 랜덤이 없어 같은 답이면 늘 같다. */
final class TeamRanking {

    private static final int MAX_TEAMS = 3;

    private TeamRanking() {
    }

    /**
     * @param teamOrder teams.csv 순서의 모든 팀 코드
     * @return 앞선 팀부터 0~3개의 팀 코드
     */
    static List<String> rank(List<Picked> picked, List<String> teamOrder) {
        Map<String, Long> total = new HashMap<>();
        Set<String> colorMatched = new HashSet<>();
        for (Picked p : picked) {
            p.choice().scores().forEach(s -> {
                total.merge(s.team(), (long) s.score(), Long::sum);
                if (p.question().color()) {
                    colorMatched.add(s.team());
                }
            });
        }
        if (total.isEmpty()) {
            return List.of(); // 모두 "상관없어요" (AC-F2-06)
        }

        int size = teamOrder.size();
        int start = (int) (picked.stream().mapToLong(p -> p.choice().no()).sum() % size);
        List<String> ranked = total.keySet().stream()
                .sorted(Comparator.comparing((String team) -> total.get(team)).reversed()
                        .thenComparing(team -> colorMatched.contains(team) ? 0 : 1)
                        // 시작 팀부터 끝까지 갔다가 첫 팀으로 이어진다
                        .thenComparing(team -> Math.floorMod(teamOrder.indexOf(team) - start, size)))
                .toList();
        long top = total.get(ranked.getFirst());
        return ranked.stream()
                .filter(team -> total.get(team) * 5 >= top * 3) // 1위의 60% 이상. 소수로 계산하지 않는다
                .limit(MAX_TEAMS)
                .toList();
    }
}
