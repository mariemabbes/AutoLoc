package tn.esprit.autoloc.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgenceAvecEmployesRequest {

    private String nom;
    private String ville;
    private String adresse;
    private String telephone;
    private List<EmployeRequest> employes = new ArrayList<>();

    public Agence toEntity() {
        Agence agence = new Agence();
        agence.setNom(this.nom);
        agence.setVille(this.ville);
        agence.setAdresse(this.adresse);
        agence.setTelephone(this.telephone);
        List<Employe> employeList = new ArrayList<>();
        for (EmployeRequest er : this.employes) {
            employeList.add(er.toEntity());
        }
        agence.setEmployes(employeList);
        return agence;
    }
}
