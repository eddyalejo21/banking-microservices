package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import ec.gob.epmmop.msaccountmovement.domain.enums.AccountType;
import ec.gob.epmmop.msaccountmovement.domain.enums.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MovementResponse(
        UUID movementId,
        LocalDateTime movementDate,
        MovementType movementType,
        BigDecimal value,
        BigDecimal balance,
        UUID accountId,
        String accountNumber,
        AccountType accountType,
        UUID clientId,
        String clientName
) {
}
