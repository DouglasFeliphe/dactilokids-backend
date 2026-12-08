package com.dactilokids.api.repository;

import com.dactilokids.api.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

  boolean existsByClassId(Long classId);
}
