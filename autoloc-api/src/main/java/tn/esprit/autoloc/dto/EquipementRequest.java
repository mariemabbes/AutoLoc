package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import tn.esprit.autoloc.domain.Equipement;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipementRequest {

    @NotBlank(message = "Le libellé est obligatoire")
    private String libelle;

    public Equipement toEntity() {
        Equipement equipement = new Equipement();
        equipement.setLibelle(this.libelle);
        return equipement;
    }
}
