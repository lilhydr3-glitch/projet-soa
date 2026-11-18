package com.hayder.locationvoiture.locationvoiture.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hayder.locationvoiture.locationvoiture.entities.Agence;

public interface AgenceRepository extends JpaRepository<Agence, Long> {
}
