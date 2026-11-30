package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeServiceImpl — Tests unitaires")
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository employeRepository;

    @InjectMocks
    private EmployeServiceImpl employeService;

    private Employe employeValide;

    @BeforeEach
    void setUp() {
        employeValide = new Employe();
        employeValide.setNom("Mansouri");
        employeValide.setPrenom("Riadh");
        employeValide.setRole(RoleEmploye.AGENT);
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand nom, prénom et rôle sont présents")
        void check_retourneTrue_quandChampsValides() {
            assertThat(employeService.check(employeValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand le nom est vide")
        void check_retourneFalse_quandNomVide() {
            employeValide.setNom("");
            assertThat(employeService.check(employeValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le prénom est null")
        void check_retourneFalse_quandPrenomNull() {
            employeValide.setPrenom(null);
            assertThat(employeService.check(employeValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le rôle est null")
        void check_retourneFalse_quandRoleNull() {
            employeValide.setRole(null);
            assertThat(employeService.check(employeValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Test
    @DisplayName("create() persiste l'employé quand les données sont valides")
    void create_persisteLEmploye() {
        Employe saved = new Employe();
        saved.setIdEmploye(1L);
        when(employeRepository.save(any(Employe.class))).thenReturn(saved);

        Employe result = employeService.create(employeValide);

        assertThat(result.getIdEmploye()).isEqualTo(1L);
        verify(employeRepository).save(employeValide);
    }

    @Test
    @DisplayName("create() lève IllegalArgumentException si id déjà présent")
    void create_leveException_quandIdNonNull() {
        employeValide.setIdEmploye(3L);
        assertThatThrownBy(() -> employeService.create(employeValide))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Test
    @DisplayName("findById() retourne l'employé quand il existe")
    void findById_retourneLEmploye_quandIlExiste() {
        employeValide.setIdEmploye(1L);
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employeValide));

        assertThat(employeService.findById(1L)).isEqualTo(employeValide);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absent")
    void findById_leveException_quandAbsent() {
        when(employeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne tous les employés")
    void findAll_retourneTousLesEmployes() {
        when(employeRepository.findAll()).thenReturn(List.of(employeValide));

        assertThat(employeService.findAll()).hasSize(1);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Test
    @DisplayName("update() met à jour les champs de l'employé")
    void update_metsAJourLEmploye() {
        Employe existant = new Employe();
        existant.setIdEmploye(1L);
        existant.setNom("Ancien");
        existant.setPrenom("Prenom");
        existant.setRole(RoleEmploye.RESPONSABLE);
        when(employeRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(employeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Employe result = employeService.update(1L, employeValide);

        assertThat(result.getNom()).isEqualTo("Mansouri");
        assertThat(result.getRole()).isEqualTo(RoleEmploye.AGENT);
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Test
    @DisplayName("deleteById() supprime l'employé existant")
    void deleteById_supprimeLEmploye() {
        when(employeRepository.existsById(1L)).thenReturn(true);

        employeService.deleteById(1L);

        verify(employeRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById() lève ResourceNotFoundException si absent")
    void deleteById_leveException_quandAbsent() {
        when(employeRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> employeService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
