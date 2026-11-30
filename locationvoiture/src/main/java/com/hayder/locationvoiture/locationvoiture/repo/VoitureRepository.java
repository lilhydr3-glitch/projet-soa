package com.hayder.locationvoiture.locationvoiture.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hayder.locationvoiture.locationvoiture.entities.Voiture;

/**
 * Atelier 02 : Spring Data JPA + Atelier 12 : recherche par mot cle.
 */
public interface VoitureRepository extends JpaRepository<Voiture, Long> {

    List<Voiture> findByAgenceIdAgence(Long idAgence);

    List<Voiture> findByCategorieIgnoreCase(String categorie);

    @Query("""
            select v from Voiture v
            where lower(v.marque) like lower(concat('%', :mc, '%'))
               or lower(v.modele) like lower(concat('%', :mc, '%'))
               or lower(coalesce(v.immatriculation, '')) like lower(concat('%', :mc, '%'))
            order by v.marque asc, v.modele asc
            """)
    List<Voiture> searchByMotCle(@Param("mc") String mc);
}
