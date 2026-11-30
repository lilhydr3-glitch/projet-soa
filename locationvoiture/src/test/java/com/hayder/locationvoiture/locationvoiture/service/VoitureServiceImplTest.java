package com.hayder.locationvoiture.locationvoiture.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.hayder.locationvoiture.locationvoiture.entities.Agence;
import com.hayder.locationvoiture.locationvoiture.entities.Voiture;
import com.hayder.locationvoiture.locationvoiture.repo.AgenceRepository;
import com.hayder.locationvoiture.locationvoiture.repo.VoitureRepository;

/**
 * Tests unitaires (sans base de donnees) de la couche service.
 * Executes par le script scripts/check.sh et par le pipeline CI.
 */
@ExtendWith(MockitoExtension.class)
class VoitureServiceImplTest {

    @Mock
    private VoitureRepository voitureRepository;

    @Mock
    private AgenceRepository agenceRepository;

    @InjectMocks
    private VoitureServiceImpl service;

    private static Voiture voiture(String marque) {
        Voiture v = new Voiture();
        v.setMarque(marque);
        v.setModele("Modele");
        return v;
    }

    @Test
    void saveVoiture_affecteLAgenceUnique_quandAucuneAgenceNEstFournie() {
        Agence agence = new Agence("Agence Tunis", "Tunis", "71000000", null);
        agence.setIdAgence(1L);
        when(agenceRepository.findAll()).thenReturn(List.of(agence));
        when(voitureRepository.save(any(Voiture.class))).thenAnswer(i -> i.getArgument(0));

        Voiture saved = service.saveVoiture(voiture("Renault"));

        assertThat(saved.getAgence()).isEqualTo(agence);
    }

    @Test
    void saveVoiture_rejetteUneAgenceInconnue() {
        Voiture v = voiture("Dacia");
        Agence inconnue = new Agence();
        inconnue.setIdAgence(99L);
        v.setAgence(inconnue);
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.saveVoiture(v))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
        verify(voitureRepository, never()).save(any(Voiture.class));
    }

    @Test
    void deleteVoiture_rejetteUnIdentifiantAbsent() {
        when(voitureRepository.existsById(42L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteVoiture(42L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
        verify(voitureRepository, never()).deleteById(42L);
    }

    @Test
    void search_sansMotCle_renvoieToutesLesVoitures() {
        List<Voiture> toutes = List.of(voiture("Peugeot"), voiture("Kia"));
        when(voitureRepository.findAll()).thenReturn(toutes);

        assertThat(service.search("   ")).isEqualTo(List.of());
        verify(voitureRepository, never()).searchByMotCle(any());
    }

    @Test
    void search_avecMotCle_nettoieEtDelegueAuRepository() {
        List<Voiture> resultat = List.of(voiture("BMW"));
        when(voitureRepository.searchByMotCle("bmw")).thenReturn(resultat);

        assertThat(service.search("  bmw  ")).isEqualTo(resultat);
    }

    @Test
    void findByCategorie_delegueAuRepository() {
        List<Voiture> suv = List.of(voiture("Jeep"));
        when(voitureRepository.findByCategorieIgnoreCase("SUV")).thenReturn(suv);

        assertThat(service.findByCategorie("SUV")).isEqualTo(suv);
    }
}
