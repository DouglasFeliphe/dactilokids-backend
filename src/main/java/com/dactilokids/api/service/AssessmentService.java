package com.dactilokids.api.service;

import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Assessment;
import com.dactilokids.api.repository.AssessmentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

@Service
public class AssessmentService extends CrudService<Assessment> {

  public AssessmentService(
      AssessmentRepository repository, ObjectMapper objectMapper, Validator validator) {
    super(repository, objectMapper, validator);
  }

  @Override
  protected Class<Assessment> entityClass() {
    return Assessment.class;
  }
}
