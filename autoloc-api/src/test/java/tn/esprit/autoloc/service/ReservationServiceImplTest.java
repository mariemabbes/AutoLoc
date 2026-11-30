package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationServiceImpl — Tests unitaires")
class ReservationServiceImplTest {

    @Mock
    private IReservationRepository reservationRepository;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Reservation reservationValide;

    @BeforeEach
    void setUp() {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);

        Client client = new Client();
        client.setIdClient(1L);

        reservationValide = new Reservation();
        reservationValide.setDateDebut(LocalDate.of(2024, 7, 1));
        reservationValide.setDateFin(LocalDate.of(2024, 7, 10));
        reservationValide.setStatut(StatutReservation.EN_ATTENTE);
        reservationValide.setVehicule(vehicule);
        reservationValide.setClient(client);
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand tous les champs obligatoires sont présents")
        void check_retourneTrue_quandDonneesValides() {
            assertThat(reservationService.check(reservationValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand la dateDebut est null")
        void check_retourneFalse_quandDateDebutNull() {
            reservationValide.setDateDebut(null);
            assertThat(reservationService.check(reservationValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand la dateFin est null")
        void check_retourneFalse_quandDateFinNull() {
            reservationValide.setDateFin(null);
            assertThat(reservationService.check(reservationValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le statut est null")
        void check_retourneFalse_quandStatutNull() {
            reservationValide.setStatut(null);
            assertThat(reservationService.check(reservationValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le véhicule est null")
        void check_retourneFalse_quandVehiculeNull() {
            reservationValide.setVehicule(null);
            assertThat(reservationService.check(reservationValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le client est null")
        void check_retourneFalse_quandClientNull() {
            reservationValide.setClient(null);
            assertThat(reservationService.check(reservationValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Test
    @DisplayName("create() persiste la réservation quand les données sont valides")
    void create_persisteLaReservation() {
        Reservation saved = new Reservation();
        saved.setIdReservation(1L);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(saved);

        Reservation result = reservationService.create(reservationValide);

        assertThat(result.getIdReservation()).isEqualTo(1L);
        verify(reservationRepository).save(reservationValide);
    }

    @Test
    @DisplayName("create() lève IllegalArgumentException si id déjà présent")
    void create_leveException_quandIdNonNull() {
        reservationValide.setIdReservation(1L);
        assertThatThrownBy(() -> reservationService.create(reservationValide))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Test
    @DisplayName("findById() retourne la réservation quand elle existe")
    void findById_retourneLaReservation_quandElleExiste() {
        reservationValide.setIdReservation(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservationValide));

        assertThat(reservationService.findById(1L)).isEqualTo(reservationValide);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absente")
    void findById_leveException_quandAbsente() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne toutes les réservations")
    void findAll_retourneToutesLesReservations() {
        when(reservationRepository.findAll()).thenReturn(List.of(reservationValide));

        assertThat(reservationService.findAll()).hasSize(1);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Test
    @DisplayName("update() met à jour le statut de la réservation")
    void update_metsAJourLeStatut() {
        Reservation existante = new Reservation();
        existante.setIdReservation(1L);
        existante.setDateDebut(LocalDate.of(2024, 1, 1));
        existante.setDateFin(LocalDate.of(2024, 1, 5));
        existante.setStatut(StatutReservation.EN_ATTENTE);
        existante.setVehicule(reservationValide.getVehicule());
        existante.setClient(reservationValide.getClient());

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        reservationValide.setStatut(StatutReservation.CONFIRMEE);
        Reservation result = reservationService.update(1L, reservationValide);

        assertThat(result.getStatut()).isEqualTo(StatutReservation.CONFIRMEE);
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Test
    @DisplayName("deleteById() supprime la réservation existante")
    void deleteById_supprimeLaReservation() {
        when(reservationRepository.existsById(1L)).thenReturn(true);

        reservationService.deleteById(1L);

        verify(reservationRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById() lève ResourceNotFoundException si absente")
    void deleteById_leveException_quandAbsente() {
        when(reservationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> reservationService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
