package com.whatisyagu.record;

import com.whatisyagu.domain.StatNote;
import org.springframework.data.jpa.repository.JpaRepository;

interface StatNoteRepository extends JpaRepository<StatNote, Long> {
}
