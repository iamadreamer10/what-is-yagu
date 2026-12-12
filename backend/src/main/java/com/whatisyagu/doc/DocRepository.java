package com.whatisyagu.doc;

import com.whatisyagu.domain.Document;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface DocRepository extends JpaRepository<Document, Long> {

    /** 꼬리표까지 한 번에 읽는다 (문서는 수십 개). */
    @EntityGraph(attributePaths = "tags")
    List<Document> findAllBy();

    @EntityGraph(attributePaths = "tags")
    Optional<Document> findBySlug(String slug);

    List<Document> findBySlugIn(Collection<String> slugs);
}
