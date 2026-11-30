package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {
    VehiculeDto toDto(Vehicule vehicule);
    Vehicule toEntity(VehiculeDto dto);
    List<VehiculeDto> toDtoList(List<Vehicule> vehicules);
}
