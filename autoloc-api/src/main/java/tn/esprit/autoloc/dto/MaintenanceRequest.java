package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import tn.esprit.autoloc.domain.Maintenance;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequest {

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    public Maintenance toEntity() {
        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(this.dateDebut);
        maintenance.setDateFin(this.dateFin);
        maintenance.setDescription(this.description);
        return maintenance;
    }
}
