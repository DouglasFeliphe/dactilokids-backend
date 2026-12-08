package com.dactilokids.api.service;

import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Session;
import com.dactilokids.api.repository.SessionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

@Service
public class SessionService extends CrudService<Session> {

  public SessionService(
      SessionRepository repository, ObjectMapper objectMapper, Validator validator) {
    super(repository, objectMapper, validator);
  }

  @Override
  protected Class<Session> entityClass() {
    return Session.class;
  }
}
