package com.hayder.locationvoiture.locationvoiture.service;

import java.util.List;

import com.hayder.locationvoiture.locationvoiture.entities.Voiture;

/**
 * Atelier 01 : couche Service (interface metier).
 */
public interface VoitureService {

    Voiture saveVoiture(Voiture voiture);

    Voiture updateVoiture(Long id, Voiture voiture);

    void deleteVoiture(Long id);

    Voiture getVoiture(Long id);

    List<Voiture> getAllVoitures();

    List<Voiture> search(String motCle);

    List<Voiture> findByAgence(Long idAgence);

    List<Voiture> findByCategorie(String categorie);
}
