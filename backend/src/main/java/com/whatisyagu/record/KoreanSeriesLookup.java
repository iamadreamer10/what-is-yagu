package com.whatisyagu.record;

import com.whatisyagu.domain.KoreanSeriesWinner;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** 그 시즌 한국시리즈 우승 기록이 있는지 본다 (시즌 최종 판정, D-071). */
interface KoreanSeriesLookup extends JpaRepository<KoreanSeriesWinner, Integer> {

    boolean existsByYear(int year);

    /** 그 해 우승팀. 현대처럼 지금 구단이 없으면 team이 null이다. */
    @Query("select w from KoreanSeriesWinner w left join fetch w.team where w.year = :year")
    Optional<KoreanSeriesWinner> findWinner(int year);
}
