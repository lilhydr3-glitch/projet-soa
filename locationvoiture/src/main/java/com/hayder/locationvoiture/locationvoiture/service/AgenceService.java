package com.hayder.locationvoiture.locationvoiture.service;

import java.util.List;

import com.hayder.locationvoiture.locationvoiture.entities.Agence;

public interface AgenceService {

    Agence saveAgence(Agence agence);

    Agence updateAgence(Long id, Agence agence);

    void deleteAgence(Long id);

    Agence getAgence(Long id);

    List<Agence> getAllAgences();
}
