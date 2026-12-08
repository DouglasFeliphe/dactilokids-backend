package com.dactilokids.api.service;

import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Mission;
import com.dactilokids.api.repository.MissionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class MissionService extends CrudService<Mission> {

  private static final Map<String, String> SORTABLE =
      Map.of("order", "order", "name", "name", "id", "id");

  public MissionService(
      MissionRepository repository, ObjectMapper objectMapper, Validator validator) {
    super(repository, objectMapper, validator);
  }

  @Override
  public List<Mission> list(String sort, String order) {
    if (sort == null || !SORTABLE.containsKey(sort)) {
      return super.list(sort, order);
    }
    return repository.findAll(Sort.by(direction(order), SORTABLE.get(sort)));
  }

  @Override
  protected Class<Mission> entityClass() {
    return Mission.class;
  }
}
