package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MaintenanceServiceImpl — Tests unitaires")
class MaintenanceServiceImplTest {

    @Mock
    private IMaintenanceRepository maintenanceRepository;

    @InjectMocks
    private MaintenanceServiceImpl maintenanceService;

    private Maintenance maintenanceValide;
    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);

        maintenanceValide = new Maintenance();
        maintenanceValide.setDateDebut(LocalDate.of(2024, 3, 1));
        maintenanceValide.setDateFin(LocalDate.of(2024, 3, 10));
        maintenanceValide.setDescription("Révision complète");
        maintenanceValide.setVehicule(vehicule);
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand dateDebut, description et vehicule sont présents")
        void check_retourneTrue_quandDonneesValides() {
            assertThat(maintenanceService.check(maintenanceValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand la dateDebut est null")
        void check_retourneFalse_quandDateDebutNull() {
            maintenanceValide.setDateDebut(null);
            assertThat(maintenanceService.check(maintenanceValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand la description est vide")
        void check_retourneFalse_quandDescriptionVide() {
            maintenanceValide.setDescription("");
            assertThat(maintenanceService.check(maintenanceValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le véhicule est null")
        void check_retourneFalse_quandVehiculeNull() {
            maintenanceValide.setVehicule(null);
            assertThat(maintenanceService.check(maintenanceValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Test
    @DisplayName("create() persiste la maintenance quand les données sont valides")
    void create_persisteLaMaintenance() {
        Maintenance saved = new Maintenance();
        saved.setIdMaintenance(1L);
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(saved);

        Maintenance result = maintenanceService.create(maintenanceValide);

        assertThat(result.getIdMaintenance()).isEqualTo(1L);
        verify(maintenanceRepository).save(maintenanceValide);
    }

    @Test
    @DisplayName("create() lève IllegalArgumentException si id déjà présent")
    void create_leveException_quandIdNonNull() {
        maintenanceValide.setIdMaintenance(1L);
        assertThatThrownBy(() -> maintenanceService.create(maintenanceValide))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Test
    @DisplayName("findById() retourne la maintenance quand elle existe")
    void findById_retourneLaMaintenance_quandElleExiste() {
        maintenanceValide.setIdMaintenance(1L);
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(maintenanceValide));

        assertThat(maintenanceService.findById(1L)).isEqualTo(maintenanceValide);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absente")
    void findById_leveException_quandAbsente() {
        when(maintenanceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> maintenanceService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne toutes les maintenances")
    void findAll_retourneToutesLesMaintenances() {
        when(maintenanceRepository.findAll()).thenReturn(List.of(maintenanceValide));

        assertThat(maintenanceService.findAll()).hasSize(1);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Test
    @DisplayName("update() met à jour les champs de la maintenance")
    void update_metsAJourLaMaintenance() {
        Maintenance existante = new Maintenance();
        existante.setIdMaintenance(1L);
        existante.setDateDebut(LocalDate.of(2023, 1, 1));
        existante.setDescription("Ancienne description");
        existante.setVehicule(vehicule);
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(maintenanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Maintenance result = maintenanceService.update(1L, maintenanceValide);

        assertThat(result.getDescription()).isEqualTo("Révision complète");
        assertThat(result.getDateDebut()).isEqualTo(LocalDate.of(2024, 3, 1));
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Test
    @DisplayName("deleteById() supprime la maintenance existante")
    void deleteById_supprimeLaMaintenance() {
        when(maintenanceRepository.existsById(1L)).thenReturn(true);

        maintenanceService.deleteById(1L);

        verify(maintenanceRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById() lève ResourceNotFoundException si absente")
    void deleteById_leveException_quandAbsente() {
        when(maintenanceRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> maintenanceService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
