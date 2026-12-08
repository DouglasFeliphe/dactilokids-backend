package com.dactilokids.api.repository;

import com.dactilokids.api.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassRepository extends JpaRepository<SchoolClass, Long> {}
