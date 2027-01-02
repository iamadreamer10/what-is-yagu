package com.whatisyagu.quiz;

import com.whatisyagu.quiz.Quiz.Picked;
import com.whatisyagu.quiz.Quiz.TeamScore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 정해진 팀마다 이유 한 줄을 고른다 (F2 명세 6.3). 팀과 순서는 건드리지 않는다. */
final class ReasonWriter {

    static final String FALLBACK = "고른 답과 잘 맞는 팀이에요";

    /** 점수가 높은 답, 그 답으로 점수를 받는 팀이 적은 답, 앞선 질문 순서. */
    private static final Comparator<Candidate> BEST_FIRST = Comparator
            .comparingInt((Candidate c) -> c.score().score()).reversed()
            .thenComparingInt(c -> c.picked().choice().scores().size())
            .thenComparingInt(c -> c.picked().question().no());

    private final ReasonPicker picker;

    ReasonWriter(ReasonPicker picker) {
        this.picker = picker;
    }

    private record Candidate(Picked picked, TeamScore score) {
    }

    /** @return teams 와 같은 순서의 이유 */
    List<String> write(List<Picked> picked, List<String> teams) {
        Set<Integer> usedQuestions = new HashSet<>();
        List<String> reasons = new ArrayList<>();
        for (String team : teams) {
            String main = candidates(picked, team, false).stream()
                    .filter(c -> !usedQuestions.contains(c.picked().question().no()))
                    .min(BEST_FIRST)
                    .map(c -> {
                        usedQuestions.add(c.picked().question().no());
                        return picker.pick(c.score().reasons());
                    })
                    .orElse(null);
            // 색은 덤이라 여러 팀에 나와도 된다
            String color = candidates(picked, team, true).stream().findFirst()
                    .map(c -> picker.pick(c.score().reasons()))
                    .orElse(null);
            reasons.add(join(main, color));
        }
        return reasons;
    }

    private static List<Candidate> candidates(List<Picked> picked, String team, boolean color) {
        return picked.stream()
                .filter(p -> p.question().color() == color && p.scoreOf(team) != null)
                .map(p -> new Candidate(p, p.scoreOf(team)))
                .toList();
    }

    /** 두 문장이면 사이에 마침표를 둔다 (wireframe/screens.md 4번). 문장 부호로 끝났으면 더하지 않는다. */
    private static String join(String main, String color) {
        if (main == null) {
            return color == null ? FALLBACK : color;
        }
        if (color == null) {
            return main;
        }
        return main + (main.matches("(?s).*[.!?]") ? " " : ". ") + color;
    }
}
