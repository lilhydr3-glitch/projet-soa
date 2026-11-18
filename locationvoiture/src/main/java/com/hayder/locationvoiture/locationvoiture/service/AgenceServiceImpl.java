package com.hayder.locationvoiture.locationvoiture.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.hayder.locationvoiture.locationvoiture.entities.Agence;
import com.hayder.locationvoiture.locationvoiture.repo.AgenceRepository;

@Service
public class AgenceServiceImpl implements AgenceService {

    private final AgenceRepository agenceRepository;

    public AgenceServiceImpl(AgenceRepository agenceRepository) {
        this.agenceRepository = agenceRepository;
    }

    @Override
    public Agence saveAgence(Agence agence) {
        agence.setIdAgence(null);
        return agenceRepository.save(agence);
    }

    @Override
    public Agence updateAgence(Long id, Agence agence) {
        agence.setIdAgence(id);
        return agenceRepository.save(agence);
    }

    @Override
    public void deleteAgence(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Agence introuvable : " + id);
        }
        agenceRepository.deleteById(id);
    }

    @Override
    public Agence getAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agence introuvable : " + id));
    }

    @Override
    public List<Agence> getAllAgences() {
        return agenceRepository.findAll();
    }
}
