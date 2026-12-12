package com.whatisyagu.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.whatisyagu.TestcontainersConfiguration;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** L2 통합: 실제 DB(Testcontainers)에서 content/ 적재. 앱이 시작할 때 진짜 content/ 가 이미 들어가 있다. */
@Tag("F1")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ContentImportTest {

    @Autowired
    ContentImportService importService;

    @Autowired
    EntityManager em;

    @TempDir
    Path dir;

    @Test
    void 시작할_때_콘텐츠가_들어간다() {
        assertThat(count("Team")).isEqualTo(10);
        assertThat(count("TeamStanding")).isEqualTo(10);
        assertThat(count("PlayerStat")).isPositive();
        assertThat(count("StatGuide")).isEqualTo(18); // 타율 5, 홈런 5, 도루 4, 평균자책점 4
        assertThat(count("StatNote")).isEqualTo(13); // 설명 부문 11 + 타율·평균자책점
    }

    @Test
    void 시작할_때_문서와_꼬리표가_들어간다() {
        assertThat(count("Document")).isEqualTo(28);
        assertThat(scalar("select count(t) from Document d join d.tags t where d.slug = 'strike-ball'"))
                .isEqualTo(4); // 누가 3 + 감정 1
    }

    @Test
    void AC_F1_03_우승_횟수는_우승_목록에서_센_값이고_현대는_세지_않는다() {
        long kiaTitles = scalar("select count(w) from KoreanSeriesWinner w where w.team.shortName = 'KIA'");
        long noTeam = scalar("select count(w) from KoreanSeriesWinner w where w.team is null");
        long all = count("KoreanSeriesWinner");
        long counted = scalar("select count(w) from KoreanSeriesWinner w where w.team is not null");
        assertThat(kiaTitles).isPositive();
        assertThat(noTeam).isPositive(); // 현대
        assertThat(counted + noTeam).isEqualTo(all);
        assertThat(scalar("select count(w) from KoreanSeriesWinner w where w.winnerNameThen like '현대%' and w.team is not null"))
                .isZero();
    }

    @Test
    void AC_F1_07_LG와_두산이_같은_구장을_받는다() {
        long same = scalar("select count(distinct t.stadium.id) from Team t where t.shortName in ('LG', '두산')");
        assertThat(same).isEqualTo(1);
        assertThat(count("Stadium")).isEqualTo(9);
    }

    @Test
    void AC_F1_21_적재가_실패하면_이전_표가_그대로다() throws IOException {
        copyContent();
        Path standings = dir.resolve("records/2026/team_standings.csv");
        String text = Files.readString(standings, StandardCharsets.UTF_8).replace("\r\n", "\n");
        Files.writeString(standings, text.replace("1,KT,144,90,49,5,", "1,KT,144,90,49,6,"), StandardCharsets.UTF_8);

        long teamsBefore = count("Team");
        long statsBefore = count("PlayerStat");
        assertThatThrownBy(() -> importService.importFrom(dir)).isInstanceOf(ContentFormatException.class);

        assertThat(count("Team")).isEqualTo(teamsBefore);
        assertThat(count("PlayerStat")).isEqualTo(statsBefore);
    }

    @Test
    void 두_번_넣어도_결과가_같다() {
        importService.importFrom(Path.of("../content"));
        importService.importFrom(Path.of("../content"));
        assertThat(count("Team")).isEqualTo(10);
        assertThat(count("TeamStanding")).isEqualTo(10);
    }

    private long count(String entity) {
        return scalar("select count(e) from " + entity + " e");
    }

    private long scalar(String jpql) {
        return em.createQuery(jpql, Long.class).getSingleResult();
    }

    private void copyContent() throws IOException {
        Path source = Path.of("../content");
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path p : (Iterable<Path>) paths::iterator) {
                Path target = dir.resolve(source.relativize(p).toString());
                if (Files.isDirectory(p)) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(p, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
