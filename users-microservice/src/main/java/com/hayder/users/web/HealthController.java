package com.hayder.users.web;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sonde de sante utilisee par Docker (HEALTHCHECK) et par la chaine CI/CD.
 * Accessible sur /users/health (context-path du service) et publique.
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "users-microservice");
        body.put("timestamp", Instant.now().toString());
        return body;
    }
}
