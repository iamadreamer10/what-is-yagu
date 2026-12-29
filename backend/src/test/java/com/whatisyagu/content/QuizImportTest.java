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
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** L2 통합: 실제 DB(Testcontainers)에 응원팀 알맹이 적재. quiz.yaml 자리에 테스트용 견본을 넣는다 (F2 명세 6.5). */
@Tag("F2")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class QuizImportTest {

    private static final String QUESTIONS = "select question_no, text, is_color from quiz_question order by question_no";
    private static final String CHOICES = """
            select q.question_no, c.choice_no, c.text from quiz_choice c
            join quiz_question q on q.id = c.question_id order by q.question_no, c.choice_no""";
    private static final String SCORES = """
            select q.question_no, c.choice_no, t.short_name, s.score, array_to_string(s.reasons, '|')
            from quiz_choice_score s join quiz_choice c on c.id = s.choice_id
            join quiz_question q on q.id = c.question_id join team t on t.id = s.team_id
            order by q.question_no, c.choice_no, s.id""";

    @Autowired
    ContentImportService importService;

    @Autowired
    EntityManager em;

    @TempDir
    Path dir;

    @Test
    void 시작할_때_진짜_알맹이_파일이_들어간다() {
        // 내용은 바뀌므로 들어갔는지와 "상관없어요"가 붙었는지만 본다
        assertThat(rows(QUESTIONS)).isNotEmpty();
        assertThat(rows(SCORES)).isNotEmpty();
        assertThat(rows("""
                select c.text from quiz_choice c where c.choice_no =
                (select max(m.choice_no) from quiz_choice m where m.question_id = c.question_id)"""))
                .hasSameSizeAs(rows(QUESTIONS)).containsOnly("상관없어요");
    }

    @Test
    @Transactional // 끝나면 되돌려 다른 테스트에 견본이 남지 않게 한다
    void AC_F2_16_견본을_바꿔_넣으면_표_3개가_통째로_바뀐다() throws IOException {
        importSample("three-questions.yaml");

        assertThat(rows(QUESTIONS)).containsExactly("1/견본 질문 1/false", "2/견본 색 질문/true", "3/견본 질문 3/false");
        assertThat(rows(CHOICES)).containsExactly(
                "1/1/견본 선택지 1-1", "1/2/견본 선택지 1-2", "1/3/상관없어요",
                "2/1/견본 색 1", "2/2/상관없어요",
                "3/1/견본 선택지 3-1", "3/2/견본 선택지 3-2", "3/3/견본 선택지 3-3", "3/4/상관없어요");
        assertThat(rows(SCORES)).containsExactly(
                "1/1/KT/3/견본 이유 가", "1/1/삼성/2/견본 이유 나|견본 이유 다", "1/2/KIA/2/견본 이유 라",
                "2/1/KT/1/견본 색 이유",
                "3/1/LG/1/견본 이유 마", "3/2/두산/1/견본 이유 바", "3/3/한화/4/견본 이유 사");

        importSample("one-question-no-color.yaml");

        assertThat(rows(QUESTIONS)).containsExactly("1/견본 질문 하나/false");
        assertThat(rows(CHOICES)).containsExactly("1/1/견본 선택지 하나", "1/2/상관없어요");
        assertThat(rows(SCORES)).containsExactly("1/1/NC/1/견본 이유");
    }

    @Test
    void AC_F2_11_없는_팀_이름이면_적재가_멈추고_이전_표가_그대로다() throws IOException {
        copyContent("three-questions.yaml");
        Path quiz = dir.resolve("quiz/quiz.yaml");
        String text = Files.readString(quiz, StandardCharsets.UTF_8);
        assertThat(text).contains("team: KIA", "team: 한화");
        Files.writeString(quiz, text.replace("team: KIA", "team: 없는팀").replace("team: 한화", "team: 모르는팀"),
                StandardCharsets.UTF_8);
        List<List<String>> before = allTables();

        assertThatThrownBy(() -> importService.importFrom(dir))
                .isInstanceOfSatisfying(ContentFormatException.class, e -> assertThat(e.problems()).containsExactly(
                        "quiz.yaml 질문 1 > 선택지 2 > 팀 1: 없는 팀 이름이다 (없는팀)",
                        "quiz.yaml 질문 3 > 선택지 3 > 팀 1: 없는 팀 이름이다 (모르는팀)"));

        assertThat(allTables()).isEqualTo(before);
    }

    @Test
    void AC_F2_11_알맹이_파일이_없으면_적재가_멈춘다() throws IOException {
        copyContent("three-questions.yaml");
        Files.delete(dir.resolve("quiz/quiz.yaml"));
        assertThatThrownBy(() -> importService.importFrom(dir))
                .isInstanceOfSatisfying(ContentFormatException.class,
                        e -> assertThat(e.problems()).containsExactly("파일이 없다: quiz/quiz.yaml"));
    }

    // ---- 도우미 ----

    /** 내부 id 까지 그대로인지 본다. 다시 넣었다면 id 가 바뀐다. */
    private List<List<String>> allTables() {
        return List.of(rows("select id, question_no, text from quiz_question order by id"),
                rows("select id, question_id, choice_no, text from quiz_choice order by id"),
                rows("select id, choice_id, team_id, score from quiz_choice_score order by id"),
                rows("select id, code from team order by id"));
    }

    private void importSample(String name) throws IOException {
        copyContent(name);
        importService.importFrom(dir);
        em.flush();
    }

    private List<String> rows(String sql) {
        List<?> found = em.createNativeQuery(sql).getResultList();
        return found.stream()
                .map(r -> r instanceof Object[] cells ? String.join("/", Stream.of(cells).map(String::valueOf).toList())
                        : String.valueOf(r))
                .toList();
    }

    /** 진짜 content/ 를 복사하고 quiz.yaml 만 견본으로 바꾼다. */
    private void copyContent(String quizSample) throws IOException {
        Path source = ContentParserTest.REAL_CONTENT;
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path p : (Iterable<Path>) paths::iterator) {
                Path target = dir.resolve(source.relativize(p).toString());
                if (Files.isDirectory(p)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(p, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        Files.copy(QuizParserTest.SAMPLES.resolve(quizSample), dir.resolve("quiz/quiz.yaml"),
                StandardCopyOption.REPLACE_EXISTING);
    }
}
