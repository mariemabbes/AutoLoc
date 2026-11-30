package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeMapper {
    EmployeDto toDto(Employe employe);
    Employe toEntity(EmployeDto dto);
    List<EmployeDto> toDtoList(List<Employe> employes);
}
