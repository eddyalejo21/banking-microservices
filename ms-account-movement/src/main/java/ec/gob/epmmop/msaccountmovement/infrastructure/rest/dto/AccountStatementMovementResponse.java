package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import ec.gob.epmmop.msaccountmovement.domain.enums.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AccountStatementMovementResponse(
        UUID movementId,
        LocalDateTime movementDate,
        MovementType movementType,
        BigDecimal value,
        BigDecimal balance
) {
}
