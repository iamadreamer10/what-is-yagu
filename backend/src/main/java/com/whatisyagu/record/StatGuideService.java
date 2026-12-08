package com.whatisyagu.record;

import com.whatisyagu.common.ApiException;
import com.whatisyagu.domain.PositionGroup;
import com.whatisyagu.domain.StatCategory;
import com.whatisyagu.domain.StatGuide;
import com.whatisyagu.domain.StatNote;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StatGuideService {

    private final StatGuideRepository guides;
    private final StatNoteRepository notes;

    StatGuideService(StatGuideRepository guides, StatNoteRepository notes) {
        this.guides = guides;
        this.notes = notes;
    }

    /** 부문 순서는 TOP 5 화면과 같다 (StatCategory 순서). 기준표도 설명도 없는 부문은 뺀다. */
    @Transactional(readOnly = true)
    StatGuidesResponse get() {
        Map<StatCategory, List<StatGuide>> bandsByStat = guides.findAllByOrderByStatAscGradeAsc().stream()
                .collect(Collectors.groupingBy(StatGuide::getStat, () -> new EnumMap<>(StatCategory.class),
                        Collectors.toList()));
        Map<StatCategory, StatNote> noteByStat = notes.findAll().stream()
                .collect(Collectors.toMap(StatNote::getStat, n -> n, (a, b) -> a, () -> new EnumMap<>(StatCategory.class)));
        if (bandsByStat.isEmpty() && noteByStat.isEmpty()) {
            throw ApiException.notFound();
        }
        int basisSeason = IntStream.concat(
                        bandsByStat.values().stream().flatMap(List::stream).mapToInt(StatGuide::getBasisSeason),
                        noteByStat.values().stream().mapToInt(StatNote::getBasisSeason))
                .max().orElseThrow();
        List<StatGuidesResponse.Card> batter = new ArrayList<>();
        List<StatGuidesResponse.Card> pitcher = new ArrayList<>();
        for (StatCategory stat : StatCategory.values()) {
            List<StatGuide> bands = bandsByStat.getOrDefault(stat, List.of());
            StatNote note = noteByStat.get(stat);
            if (bands.isEmpty() && note == null) {
                continue;
            }
            StatGuidesResponse.Card card = new StatGuidesResponse.Card(
                    stat.code(),
                    stat.koreanName(),
                    bands.isEmpty() ? null : bands.get(0).getBetter(),
                    bands.stream().map(StatGuideService::toBand).toList(),
                    note == null ? null : note.getNote(),
                    note == null ? List.of() : slugs(note.getTermSlugs()));
            (stat.group() == PositionGroup.BATTER ? batter : pitcher).add(card);
        }
        return new StatGuidesResponse(basisSeason, batter, pitcher);
    }

    private static StatGuidesResponse.Band toBand(StatGuide g) {
        return new StatGuidesResponse.Band(g.getGrade(), g.getMinValue(), g.getMaxValue(), g.getLabel(),
                g.getExplanation(), slugs(g.getTermSlugs()));
    }

    private static List<String> slugs(String[] slugs) {
        return slugs == null ? List.of() : Arrays.asList(slugs);
    }
}
