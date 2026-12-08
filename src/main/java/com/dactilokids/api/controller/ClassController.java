package com.dactilokids.api.controller;

import com.dactilokids.api.common.CrudController;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.SchoolClass;
import com.dactilokids.api.service.ClassService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/classes")
public class ClassController extends CrudController<SchoolClass> {

  private final ClassService service;

  public ClassController(ClassService service) {
    this.service = service;
  }

  @Override
  protected CrudService<SchoolClass> service() {
    return service;
  }
}
