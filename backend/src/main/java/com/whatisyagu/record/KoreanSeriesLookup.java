package com.whatisyagu.record;

import com.whatisyagu.domain.KoreanSeriesWinner;
import org.springframework.data.jpa.repository.JpaRepository;

/** 그 시즌 한국시리즈 우승 기록이 있는지 본다 (시즌 최종 판정, D-071). */
interface KoreanSeriesLookup extends JpaRepository<KoreanSeriesWinner, Integer> {

    boolean existsByYear(int year);
}
