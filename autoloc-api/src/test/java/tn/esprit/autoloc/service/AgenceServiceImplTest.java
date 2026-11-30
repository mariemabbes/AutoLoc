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
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AgenceServiceImpl — Tests unitaires")
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IEmployeService employeService;

    @InjectMocks
    private AgenceServiceImpl agenceService;

    private Agence agenceValide;

    @BeforeEach
    void setUp() {
        agenceValide = new Agence();
        agenceValide.setNom("Agence Tunis");
        agenceValide.setVille("Tunis");
        agenceValide.setAdresse("1 Rue Hedi Chaker");
        agenceValide.setTelephone("71000000");
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand nom, téléphone et ville sont renseignés")
        void check_retourneTrue_quandChampsObligatoiresPresents() {
            assertThat(agenceService.check(agenceValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand le nom est vide")
        void check_retourneFalse_quandNomVide() {
            agenceValide.setNom("");
            assertThat(agenceService.check(agenceValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le téléphone est null")
        void check_retourneFalse_quandTelephoneNull() {
            agenceValide.setTelephone(null);
            assertThat(agenceService.check(agenceValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand la ville est vide")
        void check_retourneFalse_quandVilleVide() {
            agenceValide.setVille("");
            assertThat(agenceService.check(agenceValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("crée l'agence quand les données sont valides")
        void create_sauvegardeLAgence_quandDonneesValides() {
            Agence saved = new Agence();
            saved.setIdAgence(1L);
            saved.setNom("Agence Tunis");
            saved.setVille("Tunis");
            saved.setTelephone("71000000");
            when(agenceRepository.save(any(Agence.class))).thenReturn(saved);

            Agence result = agenceService.create(agenceValide);

            assertThat(result.getIdAgence()).isEqualTo(1L);
            verify(agenceRepository).save(agenceValide);
        }

        @Test
        @DisplayName("lève IllegalArgumentException si l'identifiant est déjà renseigné")
        void create_leveException_quandIdNonNull() {
            agenceValide.setIdAgence(5L);
            assertThatThrownBy(() -> agenceService.create(agenceValide))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(agenceRepository, never()).save(any());
        }

        @Test
        @DisplayName("lève IllegalArgumentException si les données sont invalides")
        void create_leveException_quandDonneesInvalides() {
            agenceValide.setNom("");
            assertThatThrownBy(() -> agenceService.create(agenceValide))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(agenceRepository, never()).save(any());
        }
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("retourne l'agence quand elle existe")
        void findById_retourneLAgence_quandElleExiste() {
            agenceValide.setIdAgence(1L);
            when(agenceRepository.findById(1L)).thenReturn(Optional.of(agenceValide));

            Agence result = agenceService.findById(1L);

            assertThat(result).isEqualTo(agenceValide);
        }

        @Test
        @DisplayName("lève ResourceNotFoundException quand l'agence est absente")
        void findById_leveException_quandAgenceAbsente() {
            when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> agenceService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne la liste de toutes les agences")
    void findAll_retourneToutesLesAgences() {
        when(agenceRepository.findAll()).thenReturn(List.of(agenceValide));

        List<Agence> result = agenceService.findAll();

        assertThat(result).hasSize(1).contains(agenceValide);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Nested
    @DisplayName("update()")
    class UpdateTests {

        @Test
        @DisplayName("met à jour et retourne l'agence quand elle existe et les données sont valides")
        void update_metsAJourLAgence_quandDonneesValides() {
            Agence existante = new Agence();
            existante.setIdAgence(1L);
            existante.setNom("Ancienne agence");
            existante.setVille("Sfax");
            existante.setTelephone("70000000");

            when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));
            when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

            Agence result = agenceService.update(1L, agenceValide);

            assertThat(result.getNom()).isEqualTo("Agence Tunis");
            assertThat(result.getVille()).isEqualTo("Tunis");
        }

        @Test
        @DisplayName("lève ResourceNotFoundException si l'agence à modifier est absente")
        void update_leveException_quandAgenceAbsente() {
            when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> agenceService.update(99L, agenceValide))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("lève IllegalArgumentException si les données de mise à jour sont invalides")
        void update_leveException_quandDonneesInvalides() {
            Agence existante = new Agence();
            existante.setIdAgence(1L);
            existante.setNom("Existante");
            existante.setVille("Tunis");
            existante.setTelephone("71111111");
            when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));

            agenceValide.setNom("");
            assertThatThrownBy(() -> agenceService.update(1L, agenceValide))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Nested
    @DisplayName("deleteById()")
    class DeleteTests {

        @Test
        @DisplayName("supprime l'agence quand elle existe")
        void deleteById_supprimeLAgence_quandElleExiste() {
            when(agenceRepository.existsById(1L)).thenReturn(true);
            doNothing().when(agenceRepository).deleteById(1L);

            agenceService.deleteById(1L);

            verify(agenceRepository).deleteById(1L);
        }

        @Test
        @DisplayName("lève ResourceNotFoundException si l'agence est absente")
        void deleteById_leveException_quandAgenceAbsente() {
            when(agenceRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> agenceService.deleteById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
            verify(agenceRepository, never()).deleteById(any());
        }
    }

    // ===================================================================
    // hasVehicules()
    // ===================================================================
    @Nested
    @DisplayName("hasVehicules()")
    class HasVehiculesTests {

        @Test
        @DisplayName("retourne true quand l'agence possède des véhicules")
        void hasVehicules_retourneTrue_quandVehiculesPresents() {
            Vehicule v = new Vehicule();
            v.setIdVehicule(1L);
            agenceValide.setIdAgence(1L);
            agenceValide.setVehicules(Set.of(v));
            when(agenceRepository.findById(1L)).thenReturn(Optional.of(agenceValide));

            assertThat(agenceService.hasVehicules(1L)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand l'agence n'a aucun véhicule")
        void hasVehicules_retourneFalse_quandAucunVehicule() {
            agenceValide.setIdAgence(1L);
            agenceValide.setVehicules(new HashSet<>());
            when(agenceRepository.findById(1L)).thenReturn(Optional.of(agenceValide));

            assertThat(agenceService.hasVehicules(1L)).isFalse();
        }
    }

    // ===================================================================
    // simuler()
    // ===================================================================
    @Test
    @DisplayName("simuler() retourne une chaîne vide (implémentation AgenceServiceImpl)")
    void simuler_retourneStringVide() {
        String result = agenceService.simuler(agenceValide, 5, VehiculeOffre.STANDARD);
        assertThat(result).isNotNull();
    }

    // ===================================================================
    // updateAvecEmployes()
    // ===================================================================
    @Test
    @DisplayName("updateAvecEmployes() met à jour l'agence et persiste les nouveaux employés")
    void updateAvecEmployes_metsAJourEtPersisteLesEmployes() {
        Employe emp = new Employe();
        emp.setNom("Ben Ali");
        emp.setPrenom("Yassine");
        emp.setRole(RoleEmploye.AGENT);

        agenceValide.setIdAgence(1L);
        agenceValide.getEmployes().add(emp);

        Agence existante = new Agence();
        existante.setIdAgence(1L);
        existante.setNom("Ancienne");
        existante.setVille("Tunis");
        existante.setTelephone("71000000");

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));
        when(employeService.create(any(Employe.class))).thenReturn(emp);

        Agence result = agenceService.updateAvecEmployes(1L, agenceValide);

        assertThat(result.getEffectif()).isEqualTo(1);
        verify(employeService, times(1)).create(emp);
        verify(agenceRepository, atLeast(1)).save(any(Agence.class));
    }
}
