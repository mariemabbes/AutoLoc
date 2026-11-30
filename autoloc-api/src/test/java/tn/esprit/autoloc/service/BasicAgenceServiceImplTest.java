package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BasicAgenceServiceImpl — Tests unitaires")
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @InjectMocks
    private BasicAgenceServiceImpl basicAgenceService;

    private Agence agenceValide;

    @BeforeEach
    void setUp() {
        agenceValide = new Agence();
        agenceValide.setNom("Agence Sfax");
        agenceValide.setTelephone("74000000");
        agenceValide.setVille("Sfax");
        agenceValide.setAdresse("5 Avenue de la Liberté");
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand nom et téléphone sont présents")
        void check_retourneTrue_quandNomEtTelephonePresents() {
            assertThat(basicAgenceService.check(agenceValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand le nom est null")
        void check_retourneFalse_quandNomNull() {
            agenceValide.setNom(null);
            assertThat(basicAgenceService.check(agenceValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le téléphone est vide")
        void check_retourneFalse_quandTelephoneVide() {
            agenceValide.setTelephone("");
            assertThat(basicAgenceService.check(agenceValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("persiste l'agence quand les données sont valides")
        void create_persisteLAgence() {
            Agence saved = new Agence();
            saved.setIdAgence(1L);
            when(agenceRepository.save(any(Agence.class))).thenReturn(saved);

            Agence result = basicAgenceService.create(agenceValide);

            assertThat(result.getIdAgence()).isEqualTo(1L);
            verify(agenceRepository).save(agenceValide);
        }

        @Test
        @DisplayName("lève IllegalArgumentException si l'id est déjà renseigné")
        void create_leveException_quandIdNonNull() {
            agenceValide.setIdAgence(1L);
            assertThatThrownBy(() -> basicAgenceService.create(agenceValide))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("identifiant non null");
        }

        @Test
        @DisplayName("lève IllegalArgumentException si les données sont invalides")
        void create_leveException_quandDonneesInvalides() {
            agenceValide.setNom("");
            assertThatThrownBy(() -> basicAgenceService.create(agenceValide))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("invalides");
        }
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Test
    @DisplayName("findById() retourne l'agence quand elle existe")
    void findById_retourneLAgence_quandElleExiste() {
        agenceValide.setIdAgence(1L);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agenceValide));

        assertThat(basicAgenceService.findById(1L)).isEqualTo(agenceValide);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absente")
    void findById_leveException_quandAbsente() {
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> basicAgenceService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne toutes les agences")
    void findAll_retourneToutesLesAgences() {
        when(agenceRepository.findAll()).thenReturn(List.of(agenceValide));

        assertThat(basicAgenceService.findAll()).hasSize(1);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Test
    @DisplayName("update() met à jour les champs de l'agence existante")
    void update_metsAJourLAgence() {
        Agence existante = new Agence();
        existante.setIdAgence(1L);
        existante.setNom("Ancienne");
        existante.setTelephone("70000000");
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence result = basicAgenceService.update(1L, agenceValide);

        assertThat(result.getNom()).isEqualTo("Agence Sfax");
        assertThat(result.getTelephone()).isEqualTo("74000000");
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Test
    @DisplayName("deleteById() supprime l'agence existante")
    void deleteById_supprimeLAgence() {
        when(agenceRepository.existsById(1L)).thenReturn(true);

        basicAgenceService.deleteById(1L);

        verify(agenceRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById() lève ResourceNotFoundException si absente")
    void deleteById_leveException_quandAbsente() {
        when(agenceRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> basicAgenceService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // hasVehicules()
    // ===================================================================
    @Test
    @DisplayName("hasVehicules() retourne toujours false (implémentation basique)")
    void hasVehicules_retourneFalse() {
        assertThat(basicAgenceService.hasVehicules(1L)).isFalse();
    }

    // ===================================================================
    // simuler()
    // ===================================================================
    @Test
    @DisplayName("simuler() retourne un message explicatif non vide")
    void simuler_retourneMessageExplicatif() {
        String result = basicAgenceService.simuler(agenceValide, 5, VehiculeOffre.STANDARD);
        assertThat(result).isNotBlank();
    }

    // ===================================================================
    // updateAvecEmployes()
    // ===================================================================
    @Test
    @DisplayName("updateAvecEmployes() retourne null (non implémenté)")
    void updateAvecEmployes_retourneNull() {
        assertThat(basicAgenceService.updateAvecEmployes(1L, agenceValide)).isNull();
    }
}
