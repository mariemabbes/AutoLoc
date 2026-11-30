package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaiementMapper {
    PaiementDto toDto(Paiement paiement);
    Paiement toEntity(PaiementDto dto);
    List<PaiementDto> toDtoList(List<Paiement> paiements);
}
