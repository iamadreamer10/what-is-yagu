package com.whatisyagu.content;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/** 응원팀 테스트용 콘텐츠 폴더. 진짜 quiz.yaml 의 내용에는 기대지 않는다 (F2 명세 6.5). */
public final class SampleContent {

    private SampleContent() {
    }

    /** 진짜 content/ 를 dir 에 복사하고 quiz.yaml 만 견본(src/test/resources/quiz/)으로 바꾼다. */
    public static void copyWithQuiz(Path dir, String quizSample) throws IOException {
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
