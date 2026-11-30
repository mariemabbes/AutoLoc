package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgenceMapper {

    AgenceDto toDto(Agence agence);

    Agence toEntity(AgenceDto dto);

    List<AgenceDto> toDtoList(List<Agence> agences);

    List<Agence> toEntityList(List<AgenceDto> dtos);
}
