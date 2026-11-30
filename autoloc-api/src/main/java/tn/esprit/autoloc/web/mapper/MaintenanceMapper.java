package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MaintenanceMapper {
    MaintenanceDto toDto(Maintenance maintenance);
    Maintenance toEntity(MaintenanceDto dto);
    List<MaintenanceDto> toDtoList(List<Maintenance> maintenances);
}
