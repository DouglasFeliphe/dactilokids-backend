package com.dactilokids.api.controller;

import com.dactilokids.api.common.CrudController;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Mission;
import com.dactilokids.api.service.MissionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/missions")
public class MissionController extends CrudController<Mission> {

  private final MissionService service;

  public MissionController(MissionService service) {
    this.service = service;
  }

  @Override
  protected CrudService<Mission> service() {
    return service;
  }
}
