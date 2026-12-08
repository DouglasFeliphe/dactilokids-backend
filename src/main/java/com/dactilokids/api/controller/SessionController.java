package com.dactilokids.api.controller;

import com.dactilokids.api.common.CrudController;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Session;
import com.dactilokids.api.service.SessionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sessions")
public class SessionController extends CrudController<Session> {

  private final SessionService service;

  public SessionController(SessionService service) {
    this.service = service;
  }

  @Override
  protected CrudService<Session> service() {
    return service;
  }
}
