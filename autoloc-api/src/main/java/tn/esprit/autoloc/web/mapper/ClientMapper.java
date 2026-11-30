package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    ClientDto toDto(Client client);
    Client toEntity(ClientDto dto);
    List<ClientDto> toDtoList(List<Client> clients);
}
