package ec.gob.epmmop.msaccountmovement.infrastructure.rest.controller;

import ec.gob.epmmop.msaccountmovement.application.service.MovementService;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovementController {

    private final MovementService movementService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovementResponse create(@Valid @RequestBody MovementCreateRequest request) {
        return movementService.create(request);
    }

    @GetMapping
    public List<MovementResponse> findAll() {
        return movementService.findAll();
    }

    @GetMapping("/{movementId}")
    public MovementResponse findById(@PathVariable UUID movementId) {
        return movementService.findById(movementId);
    }

    @PutMapping("/{movementId}")
    public MovementResponse update(
            @PathVariable UUID movementId,
            @Valid @RequestBody MovementUpdateRequest request
    ) {
        return movementService.update(movementId, request);
    }

    @DeleteMapping("/{movementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID movementId) {
        movementService.delete(movementId);
    }
}
