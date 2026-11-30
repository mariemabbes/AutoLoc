package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EquipementMapper {
    EquipementDto toDto(Equipement equipement);
    Equipement toEntity(EquipementDto dto);
    List<EquipementDto> toDtoList(List<Equipement> equipements);
}
