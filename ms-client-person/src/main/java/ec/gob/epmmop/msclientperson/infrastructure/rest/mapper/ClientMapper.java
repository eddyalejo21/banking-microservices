package ec.gob.epmmop.msclientperson.infrastructure.rest.mapper;

import ec.gob.epmmop.msclientperson.domain.model.Client;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientCreateRequest;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientResponse;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientUpdateRequest;

public final class ClientMapper {

    private ClientMapper() {
    }

    public static Client toEntity(ClientCreateRequest request) {
        Client client = new Client();
        client.setName(request.name());
        client.setGender(request.gender());
        client.setAge(request.age());
        client.setIdentification(request.identification());
        client.setAddress(request.address());
        client.setPhone(request.phone());
        client.setPassword(request.password());
        client.setActive(request.active());
        return client;
    }

    public static void updateEntity(Client client, ClientUpdateRequest request) {
        client.setName(request.name());
        client.setGender(request.gender());
        client.setAge(request.age());
        client.setIdentification(request.identification());
        client.setAddress(request.address());
        client.setPhone(request.phone());
        client.setActive(request.active());
    }

    public static ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getClientId(),
                client.getName(),
                client.getGender(),
                client.getAge(),
                client.getIdentification(),
                client.getAddress(),
                client.getPhone(),
                client.getActive()
        );
    }
}
