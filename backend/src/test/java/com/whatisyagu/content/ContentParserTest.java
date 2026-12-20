package com.whatisyagu.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** L1 단위: content/ 검사 (DB 없음). 진짜 content/ 를 복사해 한 곳만 틀리게 만든다. */
@Tag("F1")
class ContentParserTest {

    static final Path REAL_CONTENT = Path.of("../content");

    @TempDir
    Path dir;

    @Test
    void AC_F1_20_진짜_콘텐츠는_검사를_통과한다() {
        ContentSet set = ContentParser.parse(REAL_CONTENT);
        assertThat(set.teams()).hasSize(10);
        assertThat(set.standings()).hasSize(10);
        assertThat(set.winners()).isNotEmpty();
        assertThat(set.stats()).isNotEmpty();
        assertThat(set.cheerSongs()).hasSize(10);
        assertThat(set.stadiums()).hasSize(9);
        assertThat(set.statGuides()).hasSize(18);
        assertThat(set.statNotes()).hasSize(13);
    }

    @Test
    void AC_F1_20_기준표_풀이와_용어는_비어도_되고_용어는_나눠_읽는다() {
        ContentSet set = ContentParser.parse(REAL_CONTENT);
        assertThat(set.statGuides()).allSatisfy(g -> assertThat(g.explanation()).isNull()); // D-100
        assertThat(set.statNotes())
                .filteredOn(n -> n.stat().koreanName().equals("출루율"))
                .singleElement()
                .satisfies(n -> assertThat(n.termSlugs()).containsExactly("hit", "walk", "hit-by-pitch"));
    }

    @Test
    void AC_F1_20_기준표_구간이_겹치면_잡는다() throws IOException {
        copyContent();
        replaceInFile("stat-guides/stat_guides.csv", "홈런,2026,HIGH,20,30,3,", "홈런,2026,HIGH,20,32,3,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("홈런: 구간이 겹친다");
    }

    @Test
    void AC_F1_20_기준표_구간이_비면_잡는다() throws IOException {
        copyContent();
        replaceInFile("stat-guides/stat_guides.csv", "도루,2026,HIGH,10,20,3,", "도루,2026,HIGH,12,20,3,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("도루: 구간 사이가 빈다");
    }

    @Test
    void AC_F1_20_기준표_등급이_좋은_구간부터가_아니면_잡는다() throws IOException {
        copyContent();
        replaceInFile("stat-guides/stat_guides.csv", "평균자책점,2026,LOW,0,3.00,1,", "평균자책점,2026,LOW,0,3.00,2,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("평균자책점: 0 구간의 등급은 1이어야 한다");
    }

    @Test
    void AC_F1_20_기준표에_등급_없는_부문이_있으면_잡는다() throws IOException {
        copyContent();
        replaceInFile("stat-guides/stat_guides.csv", "타율,2026,HIGH,0.330,,1,", "타점,2026,HIGH,0.330,,1,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("등급을 매기지 않는 부문이다 (타점)");
    }

    @Test
    void AC_F1_20_설명_부문의_설명이_빠지면_잡는다() throws IOException {
        copyContent();
        replaceInFile("stat-guides/stat_notes.csv", "삼진,2026,타자를 스트라이크 세 개로 잡은 수.,strikeout\n", "");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("삼진 설명이 없다");
    }

    @Test
    void AC_F1_20_승패무_합이_경기_수와_다르면_잡는다() throws IOException {
        copyContent();
        replaceInFile("records/2026/team_standings.csv", "1,KT,144,90,49,5,", "1,KT,144,90,49,6,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("승+패+무");
    }

    @Test
    void AC_F1_20_없는_팀_이름이면_잡는다() throws IOException {
        copyContent();
        replaceInFile("records/2026/batting_top5.csv", "타율,1,구자욱,삼성,", "타율,1,구자욱,없는팀,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("없는 팀 이름");
    }

    @Test
    void AC_F1_20_빠진_우승_연도를_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/korean_series_winners.csv", "1990,LG 트윈스,LG,\n", "");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("1990년 우승팀이 빠졌다");
    }

    @Test
    void AC_F1_20_팀이_열_개가_아니면_잡는다() throws IOException {
        copyContent();
        Path teams = dir.resolve("teams/teams.csv");
        String text = Files.readString(teams, StandardCharsets.UTF_8);
        Files.writeString(teams, text.substring(0, text.lastIndexOf("\nkiwoom,") + 1), StandardCharsets.UTF_8);
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("구단은 10개여야 한다");
    }

    @Test
    void AC_F1_20_문제를_모아서_한_번에_알린다() throws IOException {
        copyContent();
        replaceInFile("records/2026/team_standings.csv", "1,KT,144,90,49,5,", "1,KT,144,90,49,6,");
        replaceInFile("records/2026/batting_top5.csv", "타율,1,구자욱,삼성,", "타율,1,구자욱,없는팀,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOfSatisfying(ContentFormatException.class,
                        e -> assertThat(e.problems()).hasSize(2));
    }

    @Test
    void AC_F1_20_파일이_없으면_알린다() throws IOException {
        copyContent();
        Files.delete(dir.resolve("records/2026/season.csv"));
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("season.csv");
    }

    @Test
    void AC_F1_20_대표_선수가_세_명이_아니면_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/featured_players.csv",
                "2026,키움,이주형,BATTER,2024~2026 올스타 후보 3년 연속,content/sources/allstar_fan_votes.csv", "");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("2026 키움 대표 선수는 3명이어야 한다");
    }

    @Test
    void AC_F1_20_대표_선수의_출처가_없으면_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/featured_players.csv",
                "2024~2026 올스타 후보 3년 연속,content/sources/allstar_fan_votes.csv",
                "2024~2026 올스타 후보 3년 연속,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("source");
    }

    @Test
    void AC_F1_20_특이사항의_없는_팀_이름을_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/team_notes.csv", "2026,SSG,", "2026,없는팀,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("없는 팀 이름");
    }

    @Test
    void AC_F1_20_출처_없는_구장_사실을_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/stadiums.csv", "사직야구장,1985,23200,OUTDOOR,https://www.giantsclub.com/html/?pcode=207",
                "사직야구장,1985,23200,OUTDOOR,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("source 가 있어야 한다");
    }

    @Test
    void AC_F1_20_구장_좌표가_하나만_있으면_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/stadiums.csv", ",35.1940,129.0615", ",35.1940,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("lat 과 lng 는 둘 다");
    }

    @Test
    void AC_F1_20_한국_밖_구장_좌표를_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/stadiums.csv", ",35.1940,129.0615", ",129.0615,35.1940");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("lat 은(는) 33~39 사이다");
    }

    @Test
    void AC_F1_20_팀_표에_없는_구장을_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/stadiums.csv", "사직야구장,", "없는야구장,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("없는 구장");
    }

    @Test
    void AC_F1_20_응원가가_한_팀에_두_곡이면_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/cheer_songs.csv", "KT,마법의성,", "삼성,마법의성,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("삼성 응원가가 두 번");
    }

    @Test
    void AC_F1_20_떠난_팀의_대표_선수로_적혀_있으면_잡는다() throws IOException {
        copyContent();
        replaceInFile("teams/transfers.csv", "구자욱,삼성,SSG,", "원태인,삼성,SSG,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("떠난 팀(삼성)의 대표 선수");
    }

    // ---- 문서 (spec 5장 Document) ----

    @Test
    void AC_F1_20_진짜_문서는_검사를_통과하고_칸을_나눠_읽는다() {
        ContentSet set = ContentParser.parse(REAL_CONTENT);
        assertThat(set.docs()).hasSize(34);
        // 리그 운영 문서는 league 폴더에서 LEAGUE 종류로 읽는다 (#60)
        assertThat(set.docs()).filteredOn(d -> d.kind() == com.whatisyagu.domain.DocKind.LEAGUE)
                .extracting(ContentSet.DocRow::slug)
                .containsExactlyInAnyOrder("teams", "regular-season", "standings-rules", "postseason", "schedule");
        ContentSet.DocRow strikeBall = doc(set, "strike-ball");
        assertThat(strikeBall.title()).isEqualTo("스트라이크와 볼");
        assertThat(strikeBall.definition()).startsWith("투수의 공이 **스트라이크 존**");
        assertThat(strikeBall.explanation()).startsWith("- **스트라이크 존**");
        // 사람에게 남긴 주석은 밈 글에 들어가지 않는다
        assertThat(strikeBall.meme()).isEqualTo("\"공을 네모 안에 넣어\"");
        assertThat(strikeBall.memeVideoId()).isEqualTo("mJUuPic6N7k");
        assertThat(doc(set, "pitcher-roles").statLinks()).extracting(s -> s.code()).containsExactly("w", "hld", "sv");
        assertThat(doc(set, "positions").diagram()).isEqualTo("positions.svg");
        assertThat(doc(set, "positions").emotions()).isEmpty();
        assertThat(doc(set, "hit").meme()).isNull();
    }

    @Test
    void AC_F1_20_세로_영상_표시는_영상이_있을_때만_true_false로_쓴다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/hit.md", "display_order: 10\n", "display_order: 10\nmeme_video_vertical: true\n");
        replaceInFile("docs/basics/strike-ball.md", "meme_video_vertical: true", "meme_video_vertical: yes");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("hit.md: meme_video_vertical 만 있고 meme_video_id 이(가) 없다")
                .hasMessageContaining("strike-ball.md: meme_video_vertical 은(는) true 나 false 다 (yes)");
    }

    @Test
    void AC_F1_15_AC_F1_20_관련_문서가_없는_slug면_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/hit.md", "related: [batted-ball-out,", "related: [no-such-doc,");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("docs hit: related 에 없는 문서다 (no-such-doc)");
    }

    @Test
    void AC_F1_20_slug가_파일_이름과_다르면_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/hit.md", "slug: hit\n", "slug: hits\n");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("docs/basics/hit.md: slug(hits)가 파일 이름과 다르다");
    }

    @Test
    void AC_F1_20_없는_누가_꼬리표를_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/pitcher-roles.md", "who: [PITCHER]", "who: [PITCHERS]");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("pitcher-roles.md: who 에 없는 값이다 (PITCHERS)");
    }

    @Test
    void AC_F1_20_밈_글_없이_밈_영상만_있으면_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/strike-ball.md", "## 밈\n\n\"공을 네모 안에 넣어\"\n", "");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("strike-ball.md: 밈 글이 없으면 meme_video_id 를 둘 수 없다");
    }

    @Test
    void AC_F1_20_영상_제목이_빠지면_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/double-play.md", "scene_video_title: 끝내기 병살타 모음\n", "");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("double-play.md: scene_video_id 이(가) 있으면 scene_video_title 도 있어야 한다");
    }

    @Test
    void AC_F1_20_그림_파일이_없으면_잡는다() throws IOException {
        copyContent();
        Files.delete(dir.resolve("images/positions.svg"));
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("positions.md: 그림 파일이 없다 (images/positions.svg)");
    }

    @Test
    void AC_F1_20_그림_설명이_빠지면_잡는다() throws IOException {
        copyContent();
        Path file = dir.resolve("docs/basics/positions.md");
        String text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
        Files.writeString(file, text.replaceAll("diagram_alt: .*\n", ""), StandardCharsets.UTF_8);
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("positions.md: diagram 이(가) 있으면 diagram_alt 도 있어야 한다");
    }

    @Test
    void AC_F1_20_없는_기록_부문_코드를_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/pitcher-roles.md", "stat_links: [w, hld, sv]", "stat_links: [w, hld, save]");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("pitcher-roles.md: stat_links 에 없는 부문 코드다 (save)");
    }

    @Test
    void AC_F1_20_풀이_칸이_없거나_모르는_칸이면_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/hit.md", "## 풀이", "## 설명");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("hit.md: 모르는 칸이다 (## 설명)")
                .hasMessageContaining("hit.md: \"## 풀이\" 칸이 없거나 비었다");
    }

    @Test
    void AC_F1_20_머리말_칸_이름이_틀리면_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/hit.md", "related:", "relate:");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("hit.md: 모르는 머리말 칸이다 (relate)")
                .hasMessageContaining("hit.md: related 이(가) 비었다");
    }

    @Test
    void AC_F1_20_목록_순서가_겹치면_잡는다() throws IOException {
        copyContent();
        replaceInFile("docs/basics/pitcher-roles.md", "display_order: 28", "display_order: 27");
        assertThatThrownBy(() -> ContentParser.parse(dir))
                .isInstanceOf(ContentFormatException.class)
                .hasMessageContaining("display_order 27 이(가) 겹친다");
    }

    private static ContentSet.DocRow doc(ContentSet set, String slug) {
        return set.docs().stream().filter(d -> d.slug().equals(slug)).findFirst().orElseThrow();
    }

    private void copyContent() throws IOException {
        try (Stream<Path> paths = Files.walk(REAL_CONTENT)) {
            for (Path source : (Iterable<Path>) paths::iterator) {
                Path target = dir.resolve(REAL_CONTENT.relativize(source).toString());
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    /** 줄바꿈을 \n 으로 맞춘 뒤 한 곳만 바꾼다. 바꿀 곳이 없으면 테스트가 틀린 것이다. */
    private void replaceInFile(String relative, String from, String to) throws IOException {
        Path file = dir.resolve(relative);
        String text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertThat(text).as("바꿀 곳이 있어야 한다: " + relative).contains(from);
        Files.writeString(file, text.replace(from, to), StandardCharsets.UTF_8);
    }
}
