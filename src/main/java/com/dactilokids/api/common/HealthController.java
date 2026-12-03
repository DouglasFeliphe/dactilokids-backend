package com.dactilokids.api.common;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint simples de smoke test usado para validar que a API subiu e está respondendo.
 * Não faz parte do contrato REST consumido pelo painel.
 */
@RestController
public class HealthController {

  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok", "service", "dactilokids-api");
  }
}
