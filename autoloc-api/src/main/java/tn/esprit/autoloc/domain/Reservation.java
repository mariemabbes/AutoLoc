package tn.esprit.autoloc.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

/**
 * Q15 – Anomalie POJO désactivée :
 * Les relations @ManyToOne (Vehicule, Client) et @OneToOne (Contrat) sont
 * exclues de equals/hashCode pour éviter les boucles circulaires JPA.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long idReservation;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    private StatutReservation statut;

    @ManyToOne
    @ToString.Exclude
    private Vehicule vehicule;

    @ManyToOne
    @ToString.Exclude
    private Client client;

    @OneToOne
    @ToString.Exclude
    private Contrat contrat;
}
