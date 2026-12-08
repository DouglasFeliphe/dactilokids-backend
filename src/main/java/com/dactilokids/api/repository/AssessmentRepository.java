package com.dactilokids.api.repository;

import com.dactilokids.api.entity.Assessment;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

  List<Assessment> findTop30ByOrderByDateDesc();

  List<Assessment> findTop3ByOrderByDateDesc();

  Optional<Assessment> findFirstByOrderByDateDesc();

  Optional<Assessment> findFirstByGradeOrderByDateDesc(String grade);

  List<Assessment> findByDateGreaterThanEqualAndDateLessThan(Instant from, Instant to);
}
