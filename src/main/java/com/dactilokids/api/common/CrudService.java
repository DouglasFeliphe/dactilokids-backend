package com.dactilokids.api.common;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Validator;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public abstract class CrudService<T> {

  protected final JpaRepository<T, Long> repository;
  protected final ObjectMapper objectMapper;
  protected final Validator validator;

  protected CrudService(
      JpaRepository<T, Long> repository, ObjectMapper objectMapper, Validator validator) {
    this.repository = repository;
    this.objectMapper = objectMapper;
    this.validator = validator;
  }

  protected abstract Class<T> entityClass();

  public List<T> list(String sort, String order) {
    return repository.findAll();
  }

  public T get(Long id) {
    return repository
        .findById(id)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    entityClass().getSimpleName() + " não encontrado: " + id));
  }

  @Transactional
  public T create(JsonNode body) {
    JsonNode payload = withoutId(body);
    T entity;
    try {
      entity = objectMapper.convertValue(payload, entityClass());
    } catch (IllegalArgumentException ex) {
      throw new InvalidPayloadException("Não foi possível ler o payload.", ex);
    }
    validate(entity);
    return repository.saveAndFlush(entity);
  }

  @Transactional
  public T update(Long id, JsonNode body) {
    T existing = get(id);
    JsonNode payload = withoutId(body);
    try {
      objectMapper.updateValue(existing, payload);
    } catch (JsonMappingException ex) {
      throw new InvalidPayloadException("Não foi possível atualizar o recurso.", ex);
    }
    validate(existing);
    return repository.saveAndFlush(existing);
  }

  @Transactional
  public void delete(Long id) {
    T existing = get(id);
    repository.delete(existing);
    repository.flush();
  }

  protected static Sort.Direction direction(String order) {
    return "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
  }

  private void validate(T entity) {
    var violations = validator.validate(entity);
    if (!violations.isEmpty()) {
      String message =
          violations.stream()
              .sorted(
                  Comparator.comparing(
                      violation -> violation.getPropertyPath().toString()))
              .findFirst()
              .map(
                  violation ->
                      violation.getPropertyPath() + ": " + violation.getMessage())
              .orElse("Payload inválido.");
      throw new InvalidPayloadException(message);
    }
  }

  private JsonNode withoutId(JsonNode body) {
    JsonNode payload = body.deepCopy();
    if (payload instanceof ObjectNode objectNode) {
      objectNode.remove("id");
    }
    return payload;
  }
}
