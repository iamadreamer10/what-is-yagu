package com.whatisyagu.content;

import com.whatisyagu.content.ContentSet.CheerSongRow;
import com.whatisyagu.content.ContentSet.DocRow;
import com.whatisyagu.content.ContentSet.FeaturedRow;
import com.whatisyagu.content.ContentSet.NoteRow;
import com.whatisyagu.content.ContentSet.QuizQuestionRow;
import com.whatisyagu.content.ContentSet.StadiumRow;
import com.whatisyagu.content.ContentSet.StandingRow;
import com.whatisyagu.content.ContentSet.StatGuideRow;
import com.whatisyagu.content.ContentSet.StatNoteRow;
import com.whatisyagu.content.ContentSet.StatRow;
import com.whatisyagu.content.ContentSet.TeamRow;
import com.whatisyagu.content.ContentSet.TransferRow;
import com.whatisyagu.content.ContentSet.WinnerRow;
import com.whatisyagu.domain.DocKind;
import com.whatisyagu.domain.Emotion;
import com.whatisyagu.domain.PositionGroup;
import com.whatisyagu.domain.Roof;
import com.whatisyagu.domain.StatCategory;
import com.whatisyagu.domain.StatDirection;
import com.whatisyagu.domain.Who;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * content/ 의 파일을 읽고 검사한다. DB는 건드리지 않는다.
 * 틀린 곳은 모아서 {@link ContentFormatException} 으로 한 번에 알린다 (AC-F1-20).
 */
final class ContentParser {

    private static final int TEAM_COUNT = 10;
    private static final int FIRST_KOREAN_SERIES_YEAR = 1982;
    private static final int FEATURED_COUNT = 3;

    private final Path root;
    private final List<String> problems = new ArrayList<>();

    private ContentParser(Path root) {
        this.root = root;
    }

    static ContentSet parse(Path contentDir) {
        ContentParser parser = new ContentParser(contentDir);
        ContentSet set = parser.parseAll();
        if (!parser.problems.isEmpty()) {
            throw new ContentFormatException(parser.problems);
        }
        return set;
    }

    private ContentSet parseAll() {
        if (!Files.isDirectory(root)) {
            problems.add("콘텐츠 폴더가 없다: " + root);
            return new ContentSet(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                    List.of(), List.of(), List.of(), List.of());
        }
        List<TeamRow> teams = parseTeams();
        Set<String> teamNames = new HashSet<>();
        teams.forEach(t -> teamNames.add(t.shortName()));
        List<WinnerRow> winners = parseWinners(teamNames);
        List<StandingRow> standings = new ArrayList<>();
        List<StatRow> stats = new ArrayList<>();
        for (Path seasonDir : seasonDirs()) {
            int season = Integer.parseInt(seasonDir.getFileName().toString());
            LocalDate asOf = parseSeasonMeta(seasonDir, season);
            standings.addAll(parseStandings(seasonDir, season, asOf, teamNames));
            stats.addAll(parseStats(seasonDir.resolve("batting_top5.csv"), PositionGroup.BATTER, season, asOf, teamNames));
            stats.addAll(parseStats(seasonDir.resolve("pitching_top5.csv"), PositionGroup.PITCHER, season, asOf, teamNames));
        }
        List<FeaturedRow> featured = parseFeatured(teamNames, stats);
        List<NoteRow> notes = parseNotes(teamNames);
        List<TransferRow> transfers = parseTransfers(teamNames, featured);
        List<CheerSongRow> cheerSongs = parseCheerSongs(teamNames);
        Set<String> stadiumNames = new HashSet<>();
        teams.forEach(t -> stadiumNames.add(t.stadiumName()));
        List<StadiumRow> stadiums = parseStadiums(stadiumNames);
        List<StatGuideRow> statGuides = parseStatGuides();
        List<StatNoteRow> statNotes = parseStatNotes();
        List<DocRow> docs = parseDocs();
        List<QuizQuestionRow> quiz = parseQuiz(teamNames);
        return new ContentSet(teams, winners, standings, stats, featured, notes, transfers, cheerSongs, stadiums,
                statGuides, statNotes, docs, quiz);
    }

    // ---- 응원팀 알맹이 (F2 명세 6.6, D-136) ----

    private List<QuizQuestionRow> parseQuiz(Set<String> teamNames) {
        Path file = root.resolve("quiz/quiz.yaml");
        if (!Files.isRegularFile(file)) {
            problems.add("파일이 없다: quiz/quiz.yaml");
            return List.of();
        }
        return QuizParser.parse(file, teamNames, problems);
    }

    // ---- 기록 기준표 (D-048, D-098, D-100) ----

    private List<StatGuideRow> parseStatGuides() {
        List<Map<String, String>> rows = readOrReport(root.resolve("stat-guides/stat_guides.csv"));
        List<StatGuideRow> result = new ArrayList<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "stat_guides.csv " + line + "번째 줄";
            StatCategory stat = knownStat(r, where);
            if (stat != null && !stat.graded()) {
                problems.add(where + ": 등급을 매기지 않는 부문이다 (" + stat.koreanName() + "). 설명은 stat_notes.csv 에 쓴다");
                stat = null;
            }
            Integer season = intValue(r, "basis_season", where);
            StatDirection better = direction(r, where);
            BigDecimal min = decimalValue(r, "min_value", where);
            BigDecimal max = optionalDecimal(r, "max_value", where);
            Integer grade = intValue(r, "grade", where);
            String label = limited(r, "label", 50, where);
            String explanation = blankToNull(r.get("explanation"));
            if (explanation != null && explanation.length() > 300) {
                problems.add(where + ": explanation 은(는) 300자까지다");
                explanation = null;
            }
            if (min != null && max != null && min.compareTo(max) >= 0) {
                problems.add(where + ": min_value 가 max_value 보다 작아야 한다 (" + min + " ~ " + max + ")");
                continue;
            }
            if (stat == null || season == null || better == null || min == null || grade == null || label == null) {
                continue;
            }
            result.add(new StatGuideRow(stat, season, better, min, max, grade, label, explanation, slugs(r)));
        }
        checkBands(result);
        return result;
    }

    /**
     * 부문마다 구간이 겹치거나 비지 않는지, 등급이 1부터 빠짐없이 좋은 쪽부터 매겨졌는지 본다 (AC-F1-20).
     * 끝이 없는 구간(max 비움)은 가장 큰 값 쪽 하나뿐이다.
     */
    private void checkBands(List<StatGuideRow> rows) {
        Map<StatCategory, List<StatGuideRow>> byStat = new LinkedHashMap<>();
        rows.forEach(r -> byStat.computeIfAbsent(r.stat(), k -> new ArrayList<>()).add(r));
        byStat.forEach((stat, bands) -> {
            String name = "stat_guides.csv " + stat.koreanName();
            if (bands.stream().map(StatGuideRow::better).distinct().count() > 1) {
                problems.add(name + ": better 가 구간마다 다르다");
                return;
            }
            if (bands.stream().map(StatGuideRow::basisSeason).distinct().count() > 1) {
                problems.add(name + ": basis_season 이 구간마다 다르다");
            }
            List<StatGuideRow> sorted = new ArrayList<>(bands);
            sorted.sort((a, b) -> a.minValue().compareTo(b.minValue()));
            for (int i = 0; i < sorted.size(); i++) {
                StatGuideRow band = sorted.get(i);
                boolean last = i == sorted.size() - 1;
                if (!last && band.maxValue() == null) {
                    problems.add(name + ": 끝이 없는 구간(" + band.minValue() + " ~)이 다른 구간과 겹친다");
                } else if (!last) {
                    BigDecimal next = sorted.get(i + 1).minValue();
                    int cmp = band.maxValue().compareTo(next);
                    if (cmp > 0) {
                        problems.add(name + ": 구간이 겹친다 (" + band.maxValue() + " 와 " + next + ")");
                    } else if (cmp < 0) {
                        problems.add(name + ": 구간 사이가 빈다 (" + band.maxValue() + " ~ " + next + ")");
                    }
                } else if (band.maxValue() != null) {
                    problems.add(name + ": 가장 위 구간(" + band.minValue() + " ~)은 max_value 를 비워야 한다");
                }
            }
            // 좋은 쪽부터 1, 2, 3 … HIGH 는 큰 값이 1등급, LOW 는 작은 값이 1등급
            boolean high = bands.get(0).better() == StatDirection.HIGH;
            for (int i = 0; i < sorted.size(); i++) {
                int expected = high ? sorted.size() - i : i + 1;
                if (sorted.get(i).grade() != expected) {
                    problems.add(name + ": " + sorted.get(i).minValue() + " 구간의 등급은 " + expected
                            + "이어야 한다 (좋은 구간부터 1, 빠짐없이)");
                }
            }
        });
    }

    private List<StatNoteRow> parseStatNotes() {
        List<Map<String, String>> rows = readOrReport(root.resolve("stat-guides/stat_notes.csv"));
        List<StatNoteRow> result = new ArrayList<>();
        Set<StatCategory> seen = new HashSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "stat_notes.csv " + line + "번째 줄";
            StatCategory stat = knownStat(r, where);
            Integer season = intValue(r, "basis_season", where);
            String note = limited(r, "note", 500, where);
            if (stat != null && !seen.add(stat)) {
                problems.add(where + ": " + stat.koreanName() + " 설명이 두 줄이다");
                continue;
            }
            if (stat != null && season != null && note != null) {
                result.add(new StatNoteRow(stat, season, note, slugs(r)));
            }
        }
        // 등급이 없는 부문은 설명이 꼭 있어야 한다 (D-098)
        if (!rows.isEmpty()) {
            for (StatCategory stat : StatCategory.values()) {
                if (!stat.graded() && !seen.contains(stat)) {
                    problems.add("stat_notes.csv: " + stat.koreanName() + " 설명이 없다");
                }
            }
        }
        return result;
    }

    private StatCategory knownStat(Map<String, String> row, String where) {
        String name = required(row, "category", where);
        if (name == null) {
            return null;
        }
        StatCategory stat = StatCategory.fromKorean(name).orElse(null);
        if (stat == null) {
            problems.add(where + ": 없는 기록 부문이다 (" + name + ")");
        }
        return stat;
    }

    private StatDirection direction(Map<String, String> row, String where) {
        String value = required(row, "better", where);
        if (value == null) {
            return null;
        }
        try {
            return StatDirection.valueOf(value);
        } catch (IllegalArgumentException e) {
            problems.add(where + ": better 는 HIGH 나 LOW 다 (" + value + ")");
            return null;
        }
    }

    private BigDecimal optionalDecimal(Map<String, String> row, String column, String where) {
        String value = blankToNull(row.get(column));
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            problems.add(where + ": " + column + " 이(가) 숫자가 아니다 (" + value + ")");
            return null;
        }
    }

    /** "a|b" → [a, b]. 비면 빈 목록. 없는 slug 는 오류가 아니다 (D-097). */
    private static List<String> slugs(Map<String, String> row) {
        String value = blankToNull(row.get("term_slugs"));
        if (value == null) {
            return List.of();
        }
        return Stream.of(value.split("\\|")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    // ---- 문서 (spec 5장 Document, D-107, D-108, D-115, D-116) ----

    private static final Pattern SLUG = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");
    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final Pattern DIAGRAM_FILE = Pattern.compile("[a-z0-9-]+\\.svg");
    private static final Set<String> FRONT_KEYS = Set.of("slug", "title", "kind", "who", "emotions", "related",
            "display_order", "meme_video_id", "meme_video_title", "meme_video_vertical", "scene_video_id",
            "scene_video_title", "scene_video_vertical", "diagram", "diagram_alt", "stat_links");
    private static final List<String> SECTIONS = List.of("정의", "풀이", "밈");

    /** content/docs/<종류>/*.md. 아직 없는 종류 폴더는 문서가 없는 것이다. */
    private List<DocRow> parseDocs() {
        List<DocRow> result = new ArrayList<>();
        for (DocKind kind : DocKind.values()) {
            Path folder = root.resolve("docs").resolve(kind.folder());
            if (!Files.isDirectory(folder)) {
                continue;
            }
            try (Stream<Path> files = Files.list(folder)) {
                for (Path file : files.filter(f -> f.getFileName().toString().endsWith(".md")).sorted().toList()) {
                    DocRow row = parseDoc(file, kind);
                    if (row != null) {
                        result.add(row);
                    }
                }
            } catch (IOException e) {
                problems.add("docs/" + kind.folder() + " 폴더를 읽을 수 없다: " + e.getMessage());
            }
        }
        checkDocLinks(result);
        return result;
    }

    private DocRow parseDoc(Path file, DocKind kind) {
        String fileName = file.getFileName().toString();
        String where = "docs/" + kind.folder() + "/" + fileName;
        List<String> found = new ArrayList<>();
        MarkdownDoc doc = MarkdownDoc.read(file, found);
        found.forEach(p -> problems.add("docs/" + kind.folder() + "/" + p));
        if (doc == null) {
            return null;
        }
        Map<String, String> f = doc.frontMatter();
        f.keySet().stream().filter(k -> !FRONT_KEYS.contains(k))
                .forEach(k -> problems.add(where + ": 모르는 머리말 칸이다 (" + k + ")"));

        String slug = limited(f, "slug", 60, where);
        if (slug != null && !SLUG.matcher(slug).matches()) {
            problems.add(where + ": slug 는 영문 소문자·숫자·- 만 쓴다 (" + slug + ")");
        }
        if (slug != null && !fileName.equals(slug + ".md")) {
            problems.add(where + ": slug(" + slug + ")가 파일 이름과 다르다");
        }
        String title = limited(f, "title", 60, where);
        String kindText = required(f, "kind", where);
        if (kindText != null && !kindText.equals(kind.name())) {
            problems.add(where + ": kind(" + kindText + ")가 폴더(" + kind.name() + ")와 다르다");
        }
        Integer order = intValue(f, "display_order", where);
        List<Who> who = enumList(f, "who", Who::valueOf, where);
        List<Emotion> emotions = enumList(f, "emotions", Emotion::valueOf, where);
        List<String> related = stringList(f, "related", where);
        List<StatCategory> statLinks = optionalList(f, "stat_links", where).stream()
                .map(code -> {
                    StatCategory stat = StatCategory.fromCode(code).orElse(null);
                    if (stat == null) {
                        problems.add(where + ": stat_links 에 없는 부문 코드다 (" + code + ")");
                    }
                    return stat;
                })
                .filter(s -> s != null).distinct().toList();

        String[] memeVideo = pair(f, "meme_video_id", "meme_video_title", 100, where);
        String[] sceneVideo = pair(f, "scene_video_id", "scene_video_title", 150, where);
        for (String[] video : List.of(memeVideo, sceneVideo)) {
            if (video[0] != null && !VIDEO_ID.matcher(video[0]).matches()) {
                problems.add(where + ": 유튜브 영상 ID는 11자다 (" + video[0] + ")");
            }
        }
        boolean memeVertical = vertical(f, "meme_video_vertical", "meme_video_id", where);
        boolean sceneVertical = vertical(f, "scene_video_vertical", "scene_video_id", where);
        String[] diagram = pair(f, "diagram", "diagram_alt", 200, where);
        if (diagram[0] != null) {
            if (!DIAGRAM_FILE.matcher(diagram[0]).matches()) {
                problems.add(where + ": diagram 은 images/ 안의 .svg 파일 이름이다 (" + diagram[0] + ")");
            } else if (!Files.isRegularFile(root.resolve("images").resolve(diagram[0]))) {
                problems.add(where + ": 그림 파일이 없다 (images/" + diagram[0] + ")");
            }
        }

        Map<String, String> sections = doc.sections();
        sections.keySet().stream().filter(h -> !SECTIONS.contains(h))
                .forEach(h -> problems.add(where + ": 모르는 칸이다 (## " + h + "). 정의, 풀이, 밈만 쓴다"));
        List<String> sectionOrder = sections.keySet().stream().filter(SECTIONS::contains).toList();
        List<String> expected = SECTIONS.stream().filter(sections::containsKey).toList();
        if (!sectionOrder.equals(expected)) {
            problems.add(where + ": 칸 순서는 정의, 풀이, 밈이다");
        }
        String definition = requiredSection(sections, "정의", where);
        String explanation = requiredSection(sections, "풀이", where);
        String meme = blankToNull(sections.get("밈"));
        if (memeVideo[0] != null && meme == null) {
            problems.add(where + ": 밈 글이 없으면 meme_video_id 를 둘 수 없다 (D-107)");
        }

        if (slug == null || title == null || order == null || who == null || emotions == null || related == null
                || definition == null || explanation == null) {
            return null;
        }
        return new DocRow(slug, kind, title, definition, explanation, meme, memeVideo[0], memeVideo[1],
                memeVertical, sceneVideo[0], sceneVideo[1], sceneVertical, diagram[0], diagram[1], who, emotions, related, statLinks, order);
    }

    /** slug 가 겹치지 않는지, 같은 종류 안에서 display_order 가 겹치지 않는지, related 가 있는 문서인지 (AC-F1-15, 20). */
    private void checkDocLinks(List<DocRow> docs) {
        Set<String> slugs = new HashSet<>();
        Set<String> orders = new HashSet<>();
        for (DocRow d : docs) {
            if (!slugs.add(d.slug())) {
                problems.add("docs: slug 가 겹친다 (" + d.slug() + ")");
            }
            if (!orders.add(d.kind() + "|" + d.displayOrder())) {
                problems.add("docs/" + d.kind().folder() + ": display_order " + d.displayOrder() + " 이(가) 겹친다 ("
                        + d.slug() + ")");
            }
        }
        for (DocRow d : docs) {
            for (String target : d.related()) {
                if (target.equals(d.slug())) {
                    problems.add("docs " + d.slug() + ": related 에 자기 자신이 있다");
                } else if (!slugs.contains(target)) {
                    problems.add("docs " + d.slug() + ": related 에 없는 문서다 (" + target + ")");
                }
            }
        }
    }

    /** 둘 다 있거나 둘 다 없다. 앞은 id·파일, 뒤는 제목·설명. */
    private String[] pair(Map<String, String> f, String idKey, String textKey, int textMax, String where) {
        String id = blankToNull(f.get(idKey));
        String text = blankToNull(f.get(textKey));
        if (id != null && text == null) {
            problems.add(where + ": " + idKey + " 이(가) 있으면 " + textKey + " 도 있어야 한다");
        } else if (id == null && text != null) {
            problems.add(where + ": " + textKey + " 만 있고 " + idKey + " 이(가) 없다");
            text = null;
        }
        if (text != null && text.length() > textMax) {
            problems.add(where + ": " + textKey + " 은(는) " + textMax + "자까지다");
            text = null;
        }
        if (id != null && id.length() > 100) {
            problems.add(where + ": " + idKey + " 이(가) 너무 길다");
            id = null;
        }
        return new String[] {id, text};
    }

    /** 세로 영상(쇼츠) 표시. 없으면 가로다. 영상이 있을 때만 둔다 (D-127). */
    private boolean vertical(Map<String, String> f, String key, String idKey, String where) {
        String value = blankToNull(f.get(key));
        if (value == null) {
            return false;
        }
        if (blankToNull(f.get(idKey)) == null) {
            problems.add(where + ": " + key + " 만 있고 " + idKey + " 이(가) 없다");
        }
        if (!value.equals("true") && !value.equals("false")) {
            problems.add(where + ": " + key + " 은(는) true 나 false 다 (" + value + ")");
        }
        return value.equals("true");
    }

    private String requiredSection(Map<String, String> sections, String heading, String where) {
        String value = blankToNull(sections.get(heading));
        if (value == null) {
            problems.add(where + ": \"## " + heading + "\" 칸이 없거나 비었다");
        }
        return value;
    }

    /** 반드시 있는 목록 칸. 비어 있는 [] 는 된다. 같은 값은 한 번만 남긴다. */
    private List<String> stringList(Map<String, String> f, String key, String where) {
        String value = required(f, key, where);
        if (value == null) {
            return null;
        }
        List<String> list = MarkdownDoc.list(value);
        if (list == null) {
            problems.add(where + ": " + key + " 은(는) [a, b] 모양이다 (" + value + ")");
            return null;
        }
        return list.stream().distinct().toList();
    }

    private List<String> optionalList(Map<String, String> f, String key, String where) {
        if (blankToNull(f.get(key)) == null) {
            return List.of();
        }
        List<String> list = stringList(f, key, where);
        return list == null ? List.of() : list;
    }

    private <E extends Enum<E>> List<E> enumList(Map<String, String> f, String key, Function<String, E> valueOf,
            String where) {
        List<String> names = stringList(f, key, where);
        if (names == null) {
            return null;
        }
        List<E> result = new ArrayList<>();
        for (String name : names) {
            try {
                result.add(valueOf.apply(name));
            } catch (IllegalArgumentException e) {
                problems.add(where + ": " + key + " 에 없는 값이다 (" + name + ")");
            }
        }
        return result;
    }

    // ---- 팀 ----

    private List<TeamRow> parseTeams() {
        Path file = root.resolve("teams/teams.csv");
        List<Map<String, String>> rows = readOrReport(file);
        List<TeamRow> result = new ArrayList<>();
        Set<String> codes = new HashSet<>();
        Set<String> names = new HashSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "teams.csv " + line + "번째 줄";
            String code = required(r, "code", where);
            String shortName = required(r, "short_name", where);
            String fullName = required(r, "full_name", where);
            String city = required(r, "city", where);
            String stadium = required(r, "home_stadium", where);
            String color = required(r, "main_color", where);
            String site = required(r, "official_site", where);
            if (code != null && !codes.add(code)) {
                problems.add(where + ": code 가 겹친다 (" + code + ")");
            }
            if (shortName != null && !names.add(shortName)) {
                problems.add(where + ": short_name 이 겹친다 (" + shortName + ")");
            }
            if (site != null && !site.startsWith("http")) {
                problems.add(where + ": official_site 가 주소 형식이 아니다 (" + site + ")");
            }
            if (code == null || shortName == null || fullName == null || city == null || stadium == null
                    || color == null || site == null) {
                continue;
            }
            result.add(new TeamRow(code, shortName, fullName, city, stadium, blankToNull(r.get("verify")), color, site));
        }
        if (!rows.isEmpty() && result.size() != TEAM_COUNT) {
            problems.add("teams.csv: 구단은 " + TEAM_COUNT + "개여야 한다 (지금 " + result.size() + "개)");
        }
        return result;
    }

    // ---- 한국시리즈 우승 ----

    private List<WinnerRow> parseWinners(Set<String> teamNames) {
        Path file = root.resolve("teams/korean_series_winners.csv");
        List<Map<String, String>> rows = readOrReport(file);
        List<WinnerRow> result = new ArrayList<>();
        TreeSet<Integer> years = new TreeSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "korean_series_winners.csv " + line + "번째 줄";
            Integer year = intValue(r, "year", where);
            String then = required(r, "winner_then", where);
            String current = blankToNull(r.get("current_team"));
            if (current != null && !teamNames.contains(current)) {
                problems.add(where + ": current_team 이 없는 팀이다 (" + current + ")");
            }
            if (year == null || then == null) {
                continue;
            }
            if (!years.add(year)) {
                problems.add(where + ": " + year + "년이 두 번 나온다");
            }
            result.add(new WinnerRow(year, current, then, blankToNull(r.get("note"))));
        }
        if (!years.isEmpty()) {
            if (years.first() != FIRST_KOREAN_SERIES_YEAR) {
                problems.add("korean_series_winners.csv: " + FIRST_KOREAN_SERIES_YEAR + "년부터 있어야 한다 (첫 해 "
                        + years.first() + ")");
            }
            for (int y = years.first(); y <= years.last(); y++) {
                if (!years.contains(y)) {
                    problems.add("korean_series_winners.csv: " + y + "년 우승팀이 빠졌다");
                }
            }
        }
        return result;
    }

    // ---- 시즌 ----

    private List<Path> seasonDirs() {
        Path records = root.resolve("records");
        if (!Files.isDirectory(records)) {
            problems.add("records 폴더가 없다");
            return List.of();
        }
        try (Stream<Path> dirs = Files.list(records)) {
            List<Path> seasons = dirs.filter(Files::isDirectory)
                    .filter(p -> p.getFileName().toString().matches("\\d{4}"))
                    .sorted()
                    .toList();
            if (seasons.isEmpty()) {
                problems.add("records 폴더에 시즌 폴더(예: 2026)가 없다");
            }
            return seasons;
        } catch (IOException e) {
            problems.add("records 폴더를 읽을 수 없다: " + e.getMessage());
            return List.of();
        }
    }

    /** season.csv 의 as_of(기준 날짜). 2026은 정규시즌 마지막 날 (AC-F1-18). */
    private LocalDate parseSeasonMeta(Path seasonDir, int season) {
        Path file = seasonDir.resolve("season.csv");
        List<Map<String, String>> rows = readOrReport(file);
        if (rows.size() != 1) {
            if (Files.exists(file)) {
                problems.add(season + "/season.csv: 한 줄이어야 한다 (지금 " + rows.size() + "줄)");
            }
            return null;
        }
        String where = season + "/season.csv";
        String asOf = required(rows.get(0), "as_of", where);
        if (asOf == null) {
            return null;
        }
        try {
            return LocalDate.parse(asOf);
        } catch (DateTimeParseException e) {
            problems.add(where + ": as_of 가 날짜(YYYY-MM-DD)가 아니다 (" + asOf + ")");
            return null;
        }
    }

    private List<StandingRow> parseStandings(Path seasonDir, int season, LocalDate asOf, Set<String> teamNames) {
        Path file = seasonDir.resolve("team_standings.csv");
        List<Map<String, String>> rows = readOrReport(file);
        List<StandingRow> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = season + "/team_standings.csv " + line + "번째 줄";
            String team = required(r, "team", where);
            Integer rank = intValue(r, "rank", where);
            Integer games = intValue(r, "games", where);
            Integer wins = intValue(r, "wins", where);
            Integer losses = intValue(r, "losses", where);
            Integer draws = intValue(r, "draws", where);
            BigDecimal winPct = decimalValue(r, "win_pct", where);
            BigDecimal behind = decimalValue(r, "games_behind", where);
            String streak = required(r, "streak", where);
            BigDecimal avg = decimalValue(r, "team_avg", where);
            BigDecimal era = decimalValue(r, "team_era", where);
            if (team != null) {
                if (!teamNames.contains(team)) {
                    problems.add(where + ": 없는 팀 이름이다 (" + team + ")");
                } else if (!seen.add(team)) {
                    problems.add(where + ": " + team + " 이(가) 두 번 나온다");
                }
            }
            if (games != null && wins != null && losses != null && draws != null && wins + losses + draws != games) {
                problems.add(where + ": 승+패+무(" + (wins + losses + draws) + ")가 경기 수(" + games + ")와 다르다");
            }
            if (team == null || rank == null || games == null || wins == null || losses == null || draws == null
                    || winPct == null || behind == null || streak == null || avg == null || era == null) {
                continue;
            }
            result.add(new StandingRow(season, asOf, rank, team, games, wins, losses, draws, winPct, behind,
                    streak, avg, era));
        }
        if (!rows.isEmpty() && result.size() != TEAM_COUNT) {
            problems.add(season + "/team_standings.csv: 팀 " + TEAM_COUNT + "개가 모두 있어야 한다 (지금 "
                    + result.size() + "개)");
        }
        return result;
    }

    // ---- 선수 기록 ----

    private List<StatRow> parseStats(Path file, PositionGroup group, int season, LocalDate asOf,
            Set<String> teamNames) {
        List<Map<String, String>> rows = readOrReport(file);
        List<StatRow> result = new ArrayList<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = season + "/" + file.getFileName() + " " + line + "번째 줄";
            String category = required(r, "category", where);
            Integer rank = intValue(r, "rank", where);
            String player = required(r, "player", where);
            String team = required(r, "team", where);
            String valueText = required(r, "value", where);
            StatCategory stat = null;
            if (category != null) {
                stat = StatCategory.fromKorean(category).orElse(null);
                if (stat == null) {
                    problems.add(where + ": 모르는 부문이다 (" + category + ")");
                } else if (stat.group() != group) {
                    problems.add(where + ": 이 파일에 올 수 없는 부문이다 (" + category + ")");
                }
            }
            if (team != null && !teamNames.contains(team)) {
                problems.add(where + ": 없는 팀 이름이다 (" + team + ")");
            }
            if (rank != null && rank < 1) {
                problems.add(where + ": rank 는 1 이상이어야 한다 (" + rank + ")");
            }
            BigDecimal value = null;
            if (stat != null && valueText != null) {
                try {
                    value = stat == StatCategory.IP ? StatValues.parseInnings(valueText) : StatValues.parseDecimal(valueText);
                } catch (IllegalArgumentException e) {
                    problems.add(where + ": " + e.getMessage());
                }
            }
            if (stat == null || rank == null || player == null || team == null || valueText == null || value == null) {
                continue;
            }
            result.add(new StatRow(season, asOf, stat, rank, player, team, value, valueText));
        }
        return result;
    }

    // ---- 대표 선수, 팀 특이사항 (D-087) ----

    private List<FeaturedRow> parseFeatured(Set<String> teamNames, List<StatRow> stats) {
        List<Map<String, String>> rows = readOrReport(root.resolve("teams/featured_players.csv"));
        // 기록에 나온 선수는 투수·타자 구분이 같아야 한다 (선수는 이름 + 팀으로 하나다)
        Map<String, PositionGroup> statGroups = new HashMap<>();
        stats.forEach(s -> statGroups.put(s.playerName() + "|" + s.teamShortName(), s.stat().group()));

        List<FeaturedRow> result = new ArrayList<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        Set<String> seen = new HashSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "featured_players.csv " + line + "번째 줄";
            Integer season = intValue(r, "season", where);
            String team = knownTeam(r, "team", teamNames, where);
            String player = required(r, "player", where);
            String groupText = required(r, "position_group", where);
            String fact = limited(r, "fact", 100, where);
            String source = limited(r, "source", 300, where);
            PositionGroup group = null;
            if (groupText != null) {
                group = Stream.of(PositionGroup.values())
                        .filter(g -> g.name().equals(groupText)).findFirst().orElse(null);
                if (group == null) {
                    problems.add(where + ": position_group 은 BATTER 나 PITCHER 여야 한다 (" + groupText + ")");
                }
            }
            if (season == null || team == null || player == null || group == null) {
                continue;
            }
            int order = counts.merge(season + " " + team, 1, Integer::sum);
            if (!seen.add(season + "|" + team + "|" + player)) {
                problems.add(where + ": " + player + " 이(가) 두 번 나온다");
            }
            PositionGroup fromStats = statGroups.get(player + "|" + team);
            if (fromStats != null && fromStats != group) {
                problems.add(where + ": " + player + " 의 position_group 이 기록 파일과 다르다");
            }
            if (fact != null && source != null) {
                result.add(new FeaturedRow(season, team, player, group, order, fact, source));
            }
        }
        // 팀마다 3명. 아직 안 고른 팀은 비워 둘 수 있다 (AC-F1-17)
        counts.forEach((key, count) -> {
            if (count != FEATURED_COUNT) {
                problems.add("featured_players.csv: " + key + " 대표 선수는 " + FEATURED_COUNT + "명이어야 한다 (지금 "
                        + count + "명)");
            }
        });
        return result;
    }

    private List<NoteRow> parseNotes(Set<String> teamNames) {
        List<Map<String, String>> rows = readOrReport(root.resolve("teams/team_notes.csv"));
        List<NoteRow> result = new ArrayList<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "team_notes.csv " + line + "번째 줄";
            Integer season = intValue(r, "season", where);
            String team = knownTeam(r, "team", teamNames, where);
            String note = limited(r, "note", 200, where);
            String source = limited(r, "source", 300, where);
            if (season != null && team != null && note != null && source != null) {
                result.add(new NoteRow(season, team, note, source));
            }
        }
        return result;
    }

    // ---- 구장 사실 (D-093) ----

    private List<StadiumRow> parseStadiums(Set<String> stadiumNames) {
        List<Map<String, String>> rows = readOrReport(root.resolve("teams/stadiums.csv"));
        List<StadiumRow> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "stadiums.csv " + line + "번째 줄";
            String name = required(r, "name", where);
            if (name != null && !stadiumNames.contains(name)) {
                problems.add(where + ": teams.csv 의 home_stadium 에 없는 구장이다 (" + name + ")");
                continue;
            }
            if (name != null && !seen.add(name)) {
                problems.add(where + ": " + name + " 이(가) 두 번 나온다");
            }
            Integer opened = optionalInt(r, "opened_year", where);
            Integer capacity = optionalInt(r, "capacity", where);
            Roof roof = null;
            String roofText = blankToNull(r.get("roof"));
            if (roofText != null) {
                try {
                    roof = Roof.valueOf(roofText);
                } catch (IllegalArgumentException e) {
                    problems.add(where + ": roof 는 OUTDOOR 나 DOME 이다 (" + roofText + ")");
                }
            }
            String source = blankToNull(r.get("source"));
            if (source != null && source.length() > 300) {
                problems.add(where + ": source 은(는) 300자까지다");
            }
            // 지붕은 보면 아는 사실이라 출처가 없어도 된다. 개장 연도·좌석 수는 출처가 있어야 한다 (AC-F1-20)
            if ((opened != null || capacity != null) && source == null) {
                problems.add(where + ": 개장 연도·좌석 수가 있으면 source 가 있어야 한다");
            }
            // 좌표는 둘 다 있거나 둘 다 없다. 한국 안이어야 한다 (D-095)
            Double lat = optionalDouble(r, "lat", 33, 39, where);
            Double lng = optionalDouble(r, "lng", 124, 132, where);
            if ((lat == null) != (lng == null)) {
                problems.add(where + ": lat 과 lng 는 둘 다 쓰거나 둘 다 비운다");
                lat = null;
                lng = null;
            }
            if (name != null) {
                result.add(new StadiumRow(name, opened, capacity, roof, source, lat, lng));
            }
        }
        return result;
    }

    private Integer optionalInt(Map<String, String> row, String column, String where) {
        String value = blankToNull(row.get(column));
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            problems.add(where + ": " + column + " 은(는) 숫자다 (" + value + ")");
            return null;
        }
    }

    private Double optionalDouble(Map<String, String> row, String column, double min, double max, String where) {
        String value = blankToNull(row.get(column));
        if (value == null) {
            return null;
        }
        try {
            double d = Double.parseDouble(value);
            if (d < min || d > max) {
                problems.add(where + ": " + column + " 은(는) " + (int) min + "~" + (int) max + " 사이다 (" + value + ")");
                return null;
            }
            return d;
        } catch (NumberFormatException e) {
            problems.add(where + ": " + column + " 은(는) 숫자다 (" + value + ")");
            return null;
        }
    }

    // ---- 팀 대표 응원가 (D-092) ----

    private List<CheerSongRow> parseCheerSongs(Set<String> teamNames) {
        List<Map<String, String>> rows = readOrReport(root.resolve("teams/cheer_songs.csv"));
        List<CheerSongRow> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "cheer_songs.csv " + line + "번째 줄";
            String team = knownTeam(r, "team", teamNames, where);
            String title = limited(r, "title", 100, where);
            String source = blankToNull(r.get("source"));
            if (source != null && source.length() > 300) {
                problems.add(where + ": source 은(는) 300자까지다");
            }
            if (team != null && !seen.add(team)) {
                problems.add(where + ": " + team + " 응원가가 두 번 나온다 (팀마다 1곡)");
            }
            if (team != null && title != null) {
                result.add(new CheerSongRow(team, title, source));
            }
        }
        return result;
    }

    // ---- 이적 (D-088) ----

    private List<TransferRow> parseTransfers(Set<String> teamNames, List<FeaturedRow> featured) {
        List<Map<String, String>> rows = readOrReport(root.resolve("teams/transfers.csv"));
        List<TransferRow> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int line = 1;
        for (Map<String, String> r : rows) {
            line++;
            String where = "transfers.csv " + line + "번째 줄";
            String player = required(r, "player", where);
            String from = knownTeam(r, "from_team", teamNames, where);
            String to = knownTeam(r, "to_team", teamNames, where);
            String source = limited(r, "source", 300, where);
            if (player == null || from == null || to == null || source == null) {
                continue;
            }
            if (from.equals(to)) {
                problems.add(where + ": from_team 과 to_team 이 같다");
            }
            if (!seen.add(player + "|" + from)) {
                problems.add(where + ": " + player + " 이(가) 두 번 나온다");
            }
            if (featured.stream().anyMatch(f -> f.playerName().equals(player) && f.teamShortName().equals(from))) {
                problems.add(where + ": " + player + " 은(는) 떠난 팀(" + from + ")의 대표 선수에 있다");
            }
            result.add(new TransferRow(player, from, to));
        }
        return result;
    }

    // ---- 도우미 ----

    private String knownTeam(Map<String, String> row, String column, Set<String> teamNames, String where) {
        String team = required(row, column, where);
        if (team != null && !teamNames.contains(team)) {
            problems.add(where + ": 없는 팀 이름이다 (" + team + ")");
            return null;
        }
        return team;
    }

    private String limited(Map<String, String> row, String column, int max, String where) {
        String value = required(row, column, where);
        if (value != null && value.length() > max) {
            problems.add(where + ": " + column + " 은(는) " + max + "자까지다");
            return null;
        }
        return value;
    }


    private List<Map<String, String>> readOrReport(Path file) {
        if (!Files.isRegularFile(file)) {
            problems.add("파일이 없다: " + root.relativize(file).toString().replace('\\', '/'));
            return List.of();
        }
        try {
            return CsvReader.read(file);
        } catch (ContentFormatException e) {
            problems.addAll(e.problems());
            return List.of();
        }
    }

    private String required(Map<String, String> row, String column, String where) {
        String value = blankToNull(row.get(column));
        if (value == null) {
            problems.add(where + ": " + column + " 이(가) 비었다");
        }
        return value;
    }

    private Integer intValue(Map<String, String> row, String column, String where) {
        String value = required(row, column, where);
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            problems.add(where + ": " + column + " 이(가) 정수가 아니다 (" + value + ")");
            return null;
        }
    }

    private BigDecimal decimalValue(Map<String, String> row, String column, String where) {
        String value = required(row, column, where);
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            problems.add(where + ": " + column + " 이(가) 숫자가 아니다 (" + value + ")");
            return null;
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
