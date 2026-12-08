package com.dactilokids.api.controller;

import com.dactilokids.api.common.CrudController;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Settings;
import com.dactilokids.api.service.SettingsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/settings")
public class SettingsController extends CrudController<Settings> {

  private final SettingsService service;

  public SettingsController(SettingsService service) {
    this.service = service;
  }

  @Override
  protected CrudService<Settings> service() {
    return service;
  }
}
