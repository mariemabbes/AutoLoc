package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDto;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService, IAgenceSimulationService {

    private final IAgenceRepository agenceRepository;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository repository, IEmployeService employeService) {
        super(repository);
        this.agenceRepository = repository;
        this.employeService = employeService;
    }
    private IAgenceRepository getRepository() {
        return (IAgenceRepository) repository;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
        target.setVille(source.getVille());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getTelephone())
                && Utils.isNotEmpty(agence.getVille());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }
    @ReportBehavior(type = ReportType.HYBRID)
    @Override
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        return "";
    }

    // Q12

    @Override
    @Transactional
    public Agence updateAvecEmployes(Long id, Agence agence) {
        // 1. mettre à jour d'abord l'agence
        Agence existante = update(id, agence);

        // 2. insérer les employés via le service des employés
        List<Employe> nouveaux = new ArrayList<>(agence.getEmployes());
        for (Employe e : nouveaux) {
            existante.addEmploye(e);       // symétrisation (Q10)
            employeService.create(e);
        }

        // 3. mettre à jour l'effectif avec la taille de la liste
        existante.setEffectif(nouveaux.size());
        return agenceRepository.save(existante);
    }

    @Override
    public Agence findByNom(String nom) {
        var list = getRepository().findByNom(nom);
        if (list.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "Nom", nom);
        }

        if (list.size() >1){
            throw new MultipleChoicesException(getEntityName(), "Nom", nom);
        }

        return list.get(0);
    }

    @Override
    public List<Agence> findByAdresseContaining(String adresse) {
        return getRepository().findByAdresseContaining(adresse);
    }

    @Override
    public List<AgenceVehiculeCountDto> findAgencesAvecNbVehicules() {
        return getRepository().findAgencesAvecNbVehicules();
    }

    @Override
    @ReportBehavior(type = ReportType. LOGGER)
    @Scheduled(fixedRate = 15000)
    public void checkEffectifEmployes() {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);

        reporter.putHeader("la verification de l'effectif est en cours ...");

        List<AgenceVehiculeCountDto> agences = getRepository().findAgencesAvecNbEmployes();
        for (AgenceVehiculeCountDto dto : agences) {
            int effectifDeclare = dto.getEffectif() != null ? dto.getEffectif() : 0;
            long nbEmployesReel = dto.getNbEmployes() != null ? dto.getNbEmployes() : 0L;
            if (effectifDeclare != nbEmployesReel) {
                reporter.putEffectif(
                        "Incohérence pour l'agence " + dto.getNom()
                                + " (id=" + dto.getIdAgence() + ") : effectif=" + effectifDeclare
                                + ", nbEmployes=" + nbEmployesReel
                );
            }
        }

    }
}
