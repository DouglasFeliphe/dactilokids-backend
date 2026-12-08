package com.dactilokids.api.controller;

import com.dactilokids.api.common.CrudController;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Student;
import com.dactilokids.api.service.StudentService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
public class StudentController extends CrudController<Student> {

  private final StudentService service;

  public StudentController(StudentService service) {
    this.service = service;
  }

  @Override
  protected CrudService<Student> service() {
    return service;
  }
}
