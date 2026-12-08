package com.dactilokids.api.service;

import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Student;
import com.dactilokids.api.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

@Service
public class StudentService extends CrudService<Student> {

  public StudentService(
      StudentRepository repository, ObjectMapper objectMapper, Validator validator) {
    super(repository, objectMapper, validator);
  }

  @Override
  protected Class<Student> entityClass() {
    return Student.class;
  }
}
