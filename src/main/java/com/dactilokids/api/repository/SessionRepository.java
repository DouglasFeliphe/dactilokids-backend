package com.dactilokids.api.repository;

import com.dactilokids.api.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, Long> {

  long countByStatus(String status);
}
