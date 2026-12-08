package com.dactilokids.api.repository;

import com.dactilokids.api.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

  List<User> findByEmailAndPassword(String email, String password);
}
