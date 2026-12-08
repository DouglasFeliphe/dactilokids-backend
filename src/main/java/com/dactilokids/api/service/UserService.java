package com.dactilokids.api.service;

import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.User;
import com.dactilokids.api.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserService extends CrudService<User> {

  private final UserRepository userRepository;

  public UserService(
      UserRepository repository, ObjectMapper objectMapper, Validator validator) {
    super(repository, objectMapper, validator);
    this.userRepository = repository;
  }

  public List<User> findByCredentials(String email, String password) {
    return userRepository.findByEmailAndPassword(email, password);
  }

  @Override
  protected Class<User> entityClass() {
    return User.class;
  }
}
