package com.hayder.locationvoiture.locationvoiture.restcontrollers;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sonde de sante utilisee par Docker (HEALTHCHECK) et par la chaine CI/CD.
 * Accessible sur /locationvoiture/health (context-path du service).
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "locationvoiture");
        body.put("timestamp", Instant.now().toString());
        return body;
    }
}
