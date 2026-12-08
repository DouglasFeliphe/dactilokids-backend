package com.dactilokids.api.controller;

import com.dactilokids.api.common.CrudController;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Assessment;
import com.dactilokids.api.service.AssessmentService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/assessments")
public class AssessmentController extends CrudController<Assessment> {

  private final AssessmentService service;

  public AssessmentController(AssessmentService service) {
    this.service = service;
  }

  @Override
  protected CrudService<Assessment> service() {
    return service;
  }
}
