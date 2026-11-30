package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContratMapper {
    ContratDto toDto(Contrat contrat);
    Contrat toEntity(ContratDto dto);
    List<ContratDto> toDtoList(List<Contrat> contrats);
}
