package tn.esprit.autoloc.repository;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgenceVehiculeCountDto {
    private Long idAgence;
    private String nom;
    private String ville;
    private Long nbVehicules;
    private Integer effectif;
    private Long nbEmployes;

    // Constructeur existant pour findAgencesAvecNbVehicules()
    public AgenceVehiculeCountDto(Long idAgence, String nom, String ville, Long nbVehicules) {
        this.idAgence = idAgence;
        this.nom = nom;
        this.ville = ville;
        this.nbVehicules = nbVehicules;
    }

    // Constructeur pour les agences avec leur nombre d'employés (Q9)
    public AgenceVehiculeCountDto(Long idAgence, String nom, Integer effectif, Long nbEmployes) {
        this.idAgence = idAgence;
        this.nom = nom;
        this.effectif = effectif;
        this.nbEmployes = nbEmployes;
    }
}