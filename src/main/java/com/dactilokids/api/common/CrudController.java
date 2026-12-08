package com.dactilokids.api.common;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

public abstract class CrudController<T> {

  protected abstract CrudService<T> service();

  @GetMapping
  public List<T> list(
      @RequestParam(name = "_sort", required = false) String sort,
      @RequestParam(name = "_order", required = false) String order) {
    return service().list(sort, order);
  }

  @GetMapping("/{id}")
  public T get(@PathVariable Long id) {
    return service().get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public T create(@RequestBody JsonNode body) {
    return service().create(body);
  }

  @PutMapping("/{id}")
  public T replace(@PathVariable Long id, @RequestBody JsonNode body) {
    return service().update(id, body);
  }

  @PatchMapping("/{id}")
  public T patch(@PathVariable Long id, @RequestBody JsonNode body) {
    return service().update(id, body);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    service().delete(id);
  }
}
