package ec.gob.epmmop.msclientperson.application.service;

import ec.gob.epmmop.msclientperson.domain.model.Client;
import ec.gob.epmmop.msclientperson.domain.repository.ClientRepository;
import ec.gob.epmmop.msclientperson.infrastructure.messaging.publisher.ClientEventPublisher;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientCreateRequest;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientResponse;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientUpdateRequest;
import ec.gob.epmmop.msclientperson.infrastructure.rest.mapper.ClientMapper;
import ec.gob.epmmop.msclientperson.shared.exception.BusinessException;
import ec.gob.epmmop.msclientperson.shared.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientEventPublisher clientEventPublisher;

    @Transactional
    public ClientResponse create(ClientCreateRequest request) {
        if (clientRepository.existsByIdentification(request.identification())) {
            throw new BusinessException("Ya existe un cliente con la identificación: " + request.identification());
        }

        Client client = ClientMapper.toEntity(request);
        Client savedClient = clientRepository.save(client);

        clientEventPublisher.publishClientCreated(savedClient);

        return ClientMapper.toResponse(savedClient);
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clientRepository.findAll()
                .stream()
                .map(ClientMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(UUID clientId) {
        Client client = findClientById(clientId);
        return ClientMapper.toResponse(client);
    }

    @Transactional
    public ClientResponse update(UUID clientId, ClientUpdateRequest request) {
        Client client = findClientById(clientId);

        boolean identificationBelongsToAnotherClient = clientRepository
                .findByIdentification(request.identification())
                .filter(existingClient -> !existingClient.getClientId().equals(clientId))
                .isPresent();

        if (identificationBelongsToAnotherClient) {
            throw new BusinessException("Ya existe otro cliente con la identificación: " + request.identification());
        }

        ClientMapper.updateEntity(client, request);
        Client updatedClient = clientRepository.save(client);

        clientEventPublisher.publishClientUpdated(updatedClient);

        return ClientMapper.toResponse(updatedClient);
    }

    @Transactional
    public void delete(UUID clientId) {
        Client client = findClientById(clientId);
        clientRepository.delete(client);
    }

    private Client findClientById(UUID clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + clientId));
    }
}
