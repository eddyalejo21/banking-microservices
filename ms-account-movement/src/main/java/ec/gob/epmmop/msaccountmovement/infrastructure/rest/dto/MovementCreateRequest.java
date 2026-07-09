package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import ec.gob.epmmop.msaccountmovement.domain.enums.MovementType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MovementCreateRequest(

        @NotNull(message = "La cuenta es obligatoria")
        UUID accountId,

        LocalDateTime movementDate,

        @NotNull(message = "El tipo de movimiento es obligatorio")
        MovementType movementType,

        @NotNull(message = "El valor del movimiento es obligatorio")
        BigDecimal value
) {
}
