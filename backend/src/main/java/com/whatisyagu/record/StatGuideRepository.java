package com.whatisyagu.record;

import com.whatisyagu.domain.StatGuide;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface StatGuideRepository extends JpaRepository<StatGuide, Long> {

    /** 부문별, 좋은 구간(1등급)부터. */
    List<StatGuide> findAllByOrderByStatAscGradeAsc();
}
