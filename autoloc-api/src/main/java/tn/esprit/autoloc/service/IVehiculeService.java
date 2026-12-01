package tn.esprit.autoloc.service;

import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif (Vehicule vehicule, int nbJours , VehiculeOffre offre );

    Vehicule desaffecte(long id);
    Vehicule affecte(long id, long idAgence );


    @Transactional
    Vehicule ajouteEquipement(Long id, Long idEquipement);

    List<Vehicule> findByTarifMin(BigDecimal tarif);
}