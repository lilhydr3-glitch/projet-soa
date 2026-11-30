package com.hayder.locationvoiture.locationvoiture.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.hayder.locationvoiture.locationvoiture.entities.Agence;
import com.hayder.locationvoiture.locationvoiture.entities.Voiture;
import com.hayder.locationvoiture.locationvoiture.repo.AgenceRepository;
import com.hayder.locationvoiture.locationvoiture.repo.VoitureRepository;

/**
 * Atelier 01 : implementation de la couche Service.
 */
@Service
public class VoitureServiceImpl implements VoitureService {

    private final VoitureRepository voitureRepository;
    private final AgenceRepository agenceRepository;

    public VoitureServiceImpl(VoitureRepository voitureRepository, AgenceRepository agenceRepository) {
        this.voitureRepository = voitureRepository;
        this.agenceRepository = agenceRepository;
    }

    /**
     * Une seule agence : si le client n'envoie pas d'agence, on affecte
     * automatiquement celle qui existe en base.
     */
    private void attacherAgence(Voiture voiture) {
        Agence agence = voiture.getAgence();
        if (agence != null && agence.getIdAgence() != null) {
            voiture.setAgence(agenceRepository.findById(agence.getIdAgence())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Agence introuvable : " + agence.getIdAgence())));
            return;
        }
        agenceRepository.findAll().stream().findFirst().ifPresent(voiture::setAgence);
    }

    @Override
    public Voiture saveVoiture(Voiture voiture) {
        attacherAgence(voiture);
        voiture.setIdVoiture(null);
        return voitureRepository.save(voiture);
    }

    @Override
    public Voiture updateVoiture(Long id, Voiture voiture) {
        attacherAgence(voiture);
        voiture.setIdVoiture(id);
        return voitureRepository.save(voiture);
    }

    @Override
    public void deleteVoiture(Long id) {
        if (!voitureRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Voiture introuvable : " + id);
        }
        voitureRepository.deleteById(id);
    }

    @Override
    public Voiture getVoiture(Long id) {
        return voitureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Voiture introuvable : " + id));
    }

    @Override
    public List<Voiture> getAllVoitures() {
        return voitureRepository.findAll();
    }

    @Override
    public List<Voiture> search(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return voitureRepository.findAll();
        }
        return voitureRepository.searchByMotCle(motCle.trim());
    }

    @Override
    public List<Voiture> findByAgence(Long idAgence) {
        return voitureRepository.findByAgenceIdAgence(idAgence);
    }

    @Override
    public List<Voiture> findByCategorie(String categorie) {
        return voitureRepository.findByCategorieIgnoreCase(categorie);
    }
}
