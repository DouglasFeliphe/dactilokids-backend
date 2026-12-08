package com.dactilokids.api.service;

import com.dactilokids.api.common.ConflictException;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.SchoolClass;
import com.dactilokids.api.repository.ClassRepository;
import com.dactilokids.api.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClassService extends CrudService<SchoolClass> {

  private final StudentRepository studentRepository;

  public ClassService(
      ClassRepository repository,
      StudentRepository studentRepository,
      ObjectMapper objectMapper,
      Validator validator) {
    super(repository, objectMapper, validator);
    this.studentRepository = studentRepository;
  }

  @Override
  @Transactional
  public void delete(Long id) {
    get(id);
    if (studentRepository.existsByClassId(id)) {
      throw new ConflictException("A turma possui alunos vinculados.");
    }
    super.delete(id);
  }

  @Override
  protected Class<SchoolClass> entityClass() {
    return SchoolClass.class;
  }
}
