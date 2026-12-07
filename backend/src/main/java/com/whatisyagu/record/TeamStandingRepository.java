package com.whatisyagu.record;

import com.whatisyagu.domain.TeamStanding;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface TeamStandingRepository extends JpaRepository<TeamStanding, Long> {

    @Query("select s from TeamStanding s join fetch s.team where s.season = :season order by s.rank")
    List<TeamStanding> findBoard(int season);

    @Query("select max(s.season) from TeamStanding s")
    Optional<Integer> findLatestSeason();
}
