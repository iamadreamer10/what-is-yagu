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
