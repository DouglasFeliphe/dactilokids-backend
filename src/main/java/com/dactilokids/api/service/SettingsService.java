package com.dactilokids.api.service;

import com.dactilokids.api.common.CrudService;
import com.dactilokids.api.entity.Settings;
import com.dactilokids.api.repository.SettingsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

@Service
public class SettingsService extends CrudService<Settings> {

  public SettingsService(
      SettingsRepository repository, ObjectMapper objectMapper, Validator validator) {
    super(repository, objectMapper, validator);
  }

  @Override
  protected Class<Settings> entityClass() {
    return Settings.class;
  }
}
