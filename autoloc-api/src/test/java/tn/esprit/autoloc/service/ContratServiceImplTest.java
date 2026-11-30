package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratServiceImpl — Tests unitaires")
class ContratServiceImplTest {

    @Mock
    private IContratRepository contratRepository;

    @InjectMocks
    private ContratServiceImpl contratService;

    private Contrat contratValide;

    @BeforeEach
    void setUp() {
        contratValide = new Contrat();
        contratValide.setDateSignature(LocalDate.of(2024, 6, 1));
        contratValide.setMontantTotal(new BigDecimal("1200.00"));
        contratValide.setValide(true);
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand la date et le montant sont présents")
        void check_retourneTrue_quandDonneesValides() {
            assertThat(contratService.check(contratValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand la date de signature est null")
        void check_retourneFalse_quandDateNull() {
            contratValide.setDateSignature(null);
            assertThat(contratService.check(contratValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le montant total est null")
        void check_retourneFalse_quandMontantNull() {
            contratValide.setMontantTotal(null);
            assertThat(contratService.check(contratValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Test
    @DisplayName("create() persiste le contrat quand les données sont valides")
    void create_persisteLeContrat() {
        Contrat saved = new Contrat();
        saved.setIdContrat(1L);
        when(contratRepository.save(any(Contrat.class))).thenReturn(saved);

        Contrat result = contratService.create(contratValide);

        assertThat(result.getIdContrat()).isEqualTo(1L);
        verify(contratRepository).save(contratValide);
    }

    @Test
    @DisplayName("create() lève IllegalArgumentException si id déjà présent")
    void create_leveException_quandIdNonNull() {
        contratValide.setIdContrat(1L);
        assertThatThrownBy(() -> contratService.create(contratValide))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Test
    @DisplayName("findById() retourne le contrat quand il existe")
    void findById_retourneLeContrat_quandIlExiste() {
        contratValide.setIdContrat(1L);
        when(contratRepository.findById(1L)).thenReturn(Optional.of(contratValide));

        assertThat(contratService.findById(1L)).isEqualTo(contratValide);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absent")
    void findById_leveException_quandAbsent() {
        when(contratRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contratService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne tous les contrats")
    void findAll_retourneTousLesContrats() {
        when(contratRepository.findAll()).thenReturn(List.of(contratValide));

        assertThat(contratService.findAll()).hasSize(1);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Test
    @DisplayName("update() met à jour les champs du contrat")
    void update_metsAJourLeContrat() {
        Contrat existant = new Contrat();
        existant.setIdContrat(1L);
        existant.setDateSignature(LocalDate.of(2023, 1, 1));
        existant.setMontantTotal(new BigDecimal("500.00"));
        when(contratRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(contratRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Contrat result = contratService.update(1L, contratValide);

        assertThat(result.getMontantTotal()).isEqualByComparingTo("1200.00");
        assertThat(result.getDateSignature()).isEqualTo(LocalDate.of(2024, 6, 1));
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Test
    @DisplayName("deleteById() supprime le contrat existant")
    void deleteById_supprimeLeContrat() {
        when(contratRepository.existsById(1L)).thenReturn(true);

        contratService.deleteById(1L);

        verify(contratRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById() lève ResourceNotFoundException si absent")
    void deleteById_leveException_quandAbsent() {
        when(contratRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> contratService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
