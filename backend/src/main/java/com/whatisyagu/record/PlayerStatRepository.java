package com.whatisyagu.record;

import com.whatisyagu.domain.PlayerStat;
import com.whatisyagu.domain.StatCategory;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface PlayerStatRepository extends JpaRepository<PlayerStat, Long> {

    /** 순위 순. 같은 순위(동률)는 이름 순으로 늘 같은 순서가 되게 한다. */
    @Query("""
            select s from PlayerStat s join fetch s.player join fetch s.team
            where s.stat = :stat and s.season = :season
            order by s.rank, s.player.name
            """)
    List<PlayerStat> findBoard(StatCategory stat, int season);

    @Query("select max(s.season) from PlayerStat s")
    Optional<Integer> findLatestSeason();

    @Query("select max(s.asOf) from PlayerStat s where s.season = :season")
    Optional<LocalDate> findAsOf(int season);
}
