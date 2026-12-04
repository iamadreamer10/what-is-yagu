package com.whatisyagu.content;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 앱이 시작할 때 content/ 를 DB에 넣는다 (D-068).
 * 실패하면 예외가 그대로 올라가 앱이 뜨지 않는다. 반쯤 들어간 콘텐츠로 서비스하지 않는다.
 */
@Component
class ContentLoader implements ApplicationRunner {

    private final ContentImportService importService;
    private final Path contentDir;

    ContentLoader(ContentImportService importService, @Value("${yagu.content.path}") String contentPath) {
        this.importService = importService;
        this.contentDir = Path.of(contentPath);
    }

    @Override
    public void run(ApplicationArguments args) {
        importService.importFrom(contentDir);
    }
}
