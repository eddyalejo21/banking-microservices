package ec.gob.epmmop.msclientperson.infrastructure.rest.controller;

import ec.gob.epmmop.msclientperson.application.service.ClientService;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientCreateRequest;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientResponse;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@Valid @RequestBody ClientCreateRequest request) {
        return clientService.create(request);
    }

    @GetMapping
    public List<ClientResponse> findAll() {
        return clientService.findAll();
    }

    @GetMapping("/{clientId}")
    public ClientResponse findById(@PathVariable UUID clientId) {
        return clientService.findById(clientId);
    }

    @PutMapping("/{clientId}")
    public ClientResponse update(
            @PathVariable UUID clientId,
            @Valid @RequestBody ClientUpdateRequest request
    ) {
        return clientService.update(clientId, request);
    }

    @DeleteMapping("/{clientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID clientId) {
        clientService.delete(clientId);
    }
}
