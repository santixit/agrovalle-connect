package co.edu.uniajc.agrovalle.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Provides a lightweight readiness endpoint for the API. */
@RestController
@RequestMapping("/api/v1")
public class HealthController {
  /** Identifica la revisión que atiende el tráfico después del despliegue. */
  @GetMapping("/estado")
  public ResponseEntity<Map<String, String>> estado(
      @Value("${RENDER_GIT_COMMIT:local}") String revision) {
    return ResponseEntity.ok(Map.of("status", "UP", "service", "agrovalle-connect",
        "revision", revision));
  }

  @GetMapping("/health")
  public ResponseEntity<Map<String, String>> health() {
    return ResponseEntity.ok(Map.of("status", "UP", "service", "agrovalle-connect"));
  }
}
