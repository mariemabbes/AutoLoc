package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.util.List;

import java.math.BigDecimal;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @Operation(summary = "Lister les véhicules")
    @GetMapping
    public List<VehiculeDto> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public VehiculeDto findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @Operation(summary = "Ajouter un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto create(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeMapper.toDto(vehiculeService.create(request.toEntity()));
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{id}")
    public VehiculeDto update(@PathVariable Long id, @Valid @RequestBody VehiculeRequest request) {
        return vehiculeMapper.toDto(vehiculeService.update(id, request.toEntity()));
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }


    @PutMapping("/desaffecte/{id}")
    public VehiculeDto desaffecte(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.desaffecte(id));
    }


    @PutMapping("/affecte/{id}/{idAgence}")
    public VehiculeDto affecte(@PathVariable Long id, @PathVariable Long idAgence ) {
        return vehiculeMapper.toDto(vehiculeService.affecte(id,  idAgence));
    }

    @PutMapping("/ajoute-equipement/{id}/{idEquipement}")
    public VehiculeDto ajouteEquipement(@PathVariable Long id,
                                     @PathVariable Long idEquipement) {
        return vehiculeMapper.toDto(vehiculeService.ajouteEquipement(id, idEquipement));
    }

    @PostMapping("/findByTarif")
    public List<VehiculeDto> findByTarifMin(@RequestParam BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifMin(tarif));
    }

    @PostMapping("/findByImmatriculation")
    public VehiculeDto findByImmatriculation(@RequestParam String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.findByImmatriculation(immatriculation));
    }

    @PostMapping("/findByAgenceEffectif")
    public List<VehiculeDto> findByAgenceEffectifMin(@RequestParam Integer effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByAgenceEffectifMin(effectif));
    }

    @GetMapping("/marques")
    public List<String> findAllMarques() {
        return vehiculeService.findAllMarques();
    }
    @GetMapping("/tarif-superieur-moyenne")
    public List<VehiculeDto> findVehiculesTarifSuperieurMoyenne() {
        return vehiculeMapper.toDtoList(vehiculeService.findVehiculesTarifSuperieurMoyenne());
    }

    @PostMapping("/default")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto createDefault() {
        return vehiculeMapper.toDto(vehiculeService.createDefault());
    }


}