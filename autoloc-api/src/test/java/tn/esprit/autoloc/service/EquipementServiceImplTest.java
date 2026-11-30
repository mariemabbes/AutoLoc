package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EquipementServiceImpl — Tests unitaires")
class EquipementServiceImplTest {

    @Mock
    private IEquipementRepository equipementRepository;

    @InjectMocks
    private EquipementServiceImpl equipementService;

    private Equipement equipementValide;

    @BeforeEach
    void setUp() {
        equipementValide = new Equipement();
        equipementValide.setLibelle("GPS");
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand le libellé est renseigné")
        void check_retourneTrue_quandLibellePresent() {
            assertThat(equipementService.check(equipementValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand le libellé est vide")
        void check_retourneFalse_quandLibelleVide() {
            equipementValide.setLibelle("");
            assertThat(equipementService.check(equipementValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le libellé est null")
        void check_retourneFalse_quandLibelleNull() {
            equipementValide.setLibelle(null);
            assertThat(equipementService.check(equipementValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Test
    @DisplayName("create() persiste l'équipement quand les données sont valides")
    void create_persisteLEquipement() {
        Equipement saved = new Equipement();
        saved.setIdEquipement(1L);
        saved.setLibelle("GPS");
        when(equipementRepository.save(any(Equipement.class))).thenReturn(saved);

        Equipement result = equipementService.create(equipementValide);

        assertThat(result.getIdEquipement()).isEqualTo(1L);
        verify(equipementRepository).save(equipementValide);
    }

    @Test
    @DisplayName("create() lève IllegalArgumentException si id déjà présent")
    void create_leveException_quandIdNonNull() {
        equipementValide.setIdEquipement(5L);
        assertThatThrownBy(() -> equipementService.create(equipementValide))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("create() lève IllegalArgumentException si libellé vide")
    void create_leveException_quandLibelleVide() {
        equipementValide.setLibelle("");
        assertThatThrownBy(() -> equipementService.create(equipementValide))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Test
    @DisplayName("findById() retourne l'équipement quand il existe")
    void findById_retourneLEquipement_quandIlExiste() {
        equipementValide.setIdEquipement(1L);
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(equipementValide));

        assertThat(equipementService.findById(1L)).isEqualTo(equipementValide);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absent")
    void findById_leveException_quandAbsent() {
        when(equipementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipementService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne tous les équipements")
    void findAll_retourneTousLesEquipements() {
        when(equipementRepository.findAll()).thenReturn(List.of(equipementValide));

        assertThat(equipementService.findAll()).hasSize(1);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Test
    @DisplayName("update() met à jour le libellé de l'équipement")
    void update_metsAJourLEquipement() {
        Equipement existant = new Equipement();
        existant.setIdEquipement(1L);
        existant.setLibelle("Ancien libelle");
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(equipementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Equipement result = equipementService.update(1L, equipementValide);

        assertThat(result.getLibelle()).isEqualTo("GPS");
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Test
    @DisplayName("deleteById() supprime l'équipement existant")
    void deleteById_supprimeLEquipement() {
        when(equipementRepository.existsById(1L)).thenReturn(true);

        equipementService.deleteById(1L);

        verify(equipementRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById() lève ResourceNotFoundException si absent")
    void deleteById_leveException_quandAbsent() {
        when(equipementRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> equipementService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
