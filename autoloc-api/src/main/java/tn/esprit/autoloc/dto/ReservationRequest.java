package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequest {

    @NotNull(message = "La date de début est obligatoire")
    @FutureOrPresent(message = "La date de début doit être aujourd'hui ou dans le futur")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @FutureOrPresent(message = "La date de fin doit être aujourd'hui ou dans le futur")
    private LocalDate dateFin;

    @NotNull(message = "Le statut est obligatoire")
    private StatutReservation statut;

    @NotNull(message = "L'identifiant du véhicule est obligatoire")
    private Long idVehicule;

    @NotNull(message = "L'identifiant du client est obligatoire")
    private Long idClient;

    public Reservation toEntity() {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(this.dateDebut);
        reservation.setDateFin(this.dateFin);
        reservation.setStatut(this.statut);
        if (this.idVehicule != null) {
            Vehicule vehicule = new Vehicule();
            vehicule.setIdVehicule(this.idVehicule);
            reservation.setVehicule(vehicule);
        }
        if (this.idClient != null) {
            Client client = new Client();
            client.setIdClient(this.idClient);
            reservation.setClient(client);
        }
        return reservation;
    }
}
