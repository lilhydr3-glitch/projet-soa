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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hayder.locationvoiture.locationvoiture.entities.Voiture;
import com.hayder.locationvoiture.locationvoiture.service.VoitureService;

/**
 * Atelier 03 : Web services REST avec Spring Boot.
 */
@RestController
@RequestMapping("/api/voitures")
@CrossOrigin("*")
public class VoitureRESTController {

    private final VoitureService voitureService;

    public VoitureRESTController(VoitureService voitureService) {
        this.voitureService = voitureService;
    }

    @GetMapping
    public List<Voiture> getAllVoitures() {
        return voitureService.getAllVoitures();
    }

    @GetMapping("/{id}")
    public Voiture getVoiture(@PathVariable Long id) {
        return voitureService.getVoiture(id);
    }

    @PostMapping
    public Voiture createVoiture(@RequestBody Voiture voiture) {
        return voitureService.saveVoiture(voiture);
    }

    @PutMapping("/{id}")
    public Voiture updateVoiture(@PathVariable Long id, @RequestBody Voiture voiture) {
        return voitureService.updateVoiture(id, voiture);
    }

    @DeleteMapping("/{id}")
    public void deleteVoiture(@PathVariable Long id) {
        voitureService.deleteVoiture(id);
    }

    /** Atelier 12 : recherche par nom (marque, modele ou immatriculation). */
    @GetMapping("/search")
    public List<Voiture> search(@RequestParam(name = "mc", defaultValue = "") String mc) {
        return voitureService.search(mc);
    }

    /** Filtre par categorie (agence). */
    @GetMapping("/agence/{idAgence}")
    public List<Voiture> getVoituresByAgence(@PathVariable Long idAgence) {
        return voitureService.findByAgence(idAgence);
    }

    /** Recherche par categorie : SUV, Sport, Citadine, Berline, Luxe. */
    @GetMapping("/categorie/{categorie}")
    public List<Voiture> getVoituresByCategorie(@PathVariable String categorie) {
        return voitureService.findByCategorie(categorie);
    }
}
