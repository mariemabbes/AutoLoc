package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.AgenceAvecEmployesRequest;
import tn.esprit.autoloc.dto.AgenceRequest;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDto;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulationService;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceController {

    private final IAgenceService agenceService;
    private final IAgenceSimulationService simulationService;
    private final AgenceMapper agenceMapper;

    @GetMapping
    public List<AgenceDto> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une agence", description = "Retourne une agence à partir de son identifiant")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    public AgenceDto findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDto create(@Valid @RequestBody AgenceRequest request) {
        return agenceMapper.toDto(agenceService.create(request.toEntity()));
    }

    @PutMapping("/{id}")
    public AgenceDto update(@PathVariable Long id, @Valid @RequestBody AgenceRequest request) {
        return agenceMapper.toDto(agenceService.update(id, request.toEntity()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @GetMapping("/{id}/simuler")
    public String simuler(@PathVariable Long id,
                          @RequestParam int nbJours,
                          @RequestParam VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);
        return simulationService.simuler(agence, nbJours, offre);
    }

    @PutMapping("/{id}/employes")
    public AgenceDto updateAvecEmployes(@PathVariable Long id, @RequestBody AgenceAvecEmployesRequest request) {
        return agenceMapper.toDto(agenceService.updateAvecEmployes(id, request.toEntity()));
    }
    @PostMapping("/findByNom")
    public AgenceDto findByNom(@RequestParam String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    @PostMapping("/findByAdresse")
    public List<AgenceDto> findByAdresse(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresseContaining(adresse));
    }

    @GetMapping("/nb-vehicules")
    public List<AgenceVehiculeCountDto> findAgencesAvecNbVehicules() {
        return agenceService.findAgencesAvecNbVehicules();
    }
}