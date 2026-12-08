package com.dactilokids.api.controller;

import com.dactilokids.api.common.CrudController;
import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.User;
import com.dactilokids.api.service.UserService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController extends CrudController<User> {

  private final UserService service;

  public UserController(UserService service) {
    this.service = service;
  }

  @Override
  protected CrudService<User> service() {
    return service;
  }

  @GetMapping(params = {"email", "password"})
  public List<User> findByCredentials(
      @RequestParam String email, @RequestParam String password) {
    return service.findByCredentials(email, password);
  }
}
