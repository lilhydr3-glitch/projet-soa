package com.hayder.locationvoiture.locationvoiture.restcontrollers;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hayder.locationvoiture.locationvoiture.entities.Agence;
import com.hayder.locationvoiture.locationvoiture.service.AgenceService;

@RestController
@RequestMapping("/api/agences")
@CrossOrigin("*")
public class AgenceRESTController {

    private final AgenceService agenceService;

    public AgenceRESTController(AgenceService agenceService) {
        this.agenceService = agenceService;
    }

    @GetMapping
    public List<Agence> getAllAgences() {
        return agenceService.getAllAgences();
    }

    @GetMapping("/{id}")
    public Agence getAgence(@PathVariable Long id) {
        return agenceService.getAgence(id);
    }

    @PostMapping
    public Agence createAgence(@RequestBody Agence agence) {
        return agenceService.saveAgence(agence);
    }

    @PutMapping("/{id}")
    public Agence updateAgence(@PathVariable Long id, @RequestBody Agence agence) {
        return agenceService.updateAgence(id, agence);
    }

    @DeleteMapping("/{id}")
    public void deleteAgence(@PathVariable Long id) {
        agenceService.deleteAgence(id);
    }
}
