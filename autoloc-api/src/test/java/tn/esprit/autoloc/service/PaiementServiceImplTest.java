package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaiementServiceImpl — Tests unitaires (lecture seule)")
class PaiementServiceImplTest {

    @Mock
    private IPaiementRepository paiementRepository;

    @InjectMocks
    private PaiementServiceImpl paiementService;

    private Paiement paiement;

    @BeforeEach
    void setUp() {
        paiement = new Paiement();
        paiement.setIdPaiement(1L);
        paiement.setMontant(new BigDecimal("300.00"));
        paiement.setDatePaiement(LocalDate.of(2024, 5, 15));
        paiement.setModePaiement(ModePaiement.CARTE);
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Test
    @DisplayName("findById() retourne le paiement quand il existe")
    void findById_retourneLePaiement_quandIlExiste() {
        when(paiementRepository.findById(1L)).thenReturn(Optional.of(paiement));

        Paiement result = paiementService.findById(1L);

        assertThat(result.getMontant()).isEqualByComparingTo("300.00");
        assertThat(result.getModePaiement()).isEqualTo(ModePaiement.CARTE);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absent")
    void findById_leveException_quandAbsent() {
        when(paiementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paiementService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne tous les paiements")
    void findAll_retourneTousLesPaiements() {
        when(paiementRepository.findAll()).thenReturn(List.of(paiement));

        assertThat(paiementService.findAll()).hasSize(1);
    }

    // ===================================================================
    // Opérations d'écriture — doivent lever UnsupportedOperationException
    // ===================================================================
    @Test
    @DisplayName("create() lève UnsupportedOperationException (lecture seule)")
    void create_leveUnsupportedOperationException() {
        assertThatThrownBy(() -> paiementService.create(paiement))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("lecture seule");
    }

    @Test
    @DisplayName("update() lève UnsupportedOperationException (lecture seule)")
    void update_leveUnsupportedOperationException() {
        assertThatThrownBy(() -> paiementService.update(1L, paiement))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("lecture seule");
    }

    @Test
    @DisplayName("deleteById() lève UnsupportedOperationException (lecture seule)")
    void deleteById_leveUnsupportedOperationException() {
        assertThatThrownBy(() -> paiementService.deleteById(1L))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("lecture seule");
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Test
    @DisplayName("check() retourne true pour tout paiement non null")
    void check_retourneTrue_quandPaiementNonNull() {
        assertThat(paiementService.check(paiement, false)).isTrue();
    }
}
