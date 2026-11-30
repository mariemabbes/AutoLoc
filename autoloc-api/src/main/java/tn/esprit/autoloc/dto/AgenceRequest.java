package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import tn.esprit.autoloc.domain.Agence;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgenceRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "La ville est obligatoire")
    private String ville;

    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Size(min = 8, max = 15, message = "Le téléphone doit contenir entre 8 et 15 caractères")
    private String telephone;

    public Agence toEntity() {
        Agence agence = new Agence();
        agence.setNom(this.nom);
        agence.setVille(this.ville);
        agence.setAdresse(this.adresse);
        agence.setTelephone(this.telephone);
        return agence;
    }
}
