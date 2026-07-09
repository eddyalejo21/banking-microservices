package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import ec.gob.epmmop.msaccountmovement.domain.enums.AccountType;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID accountId,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        Boolean active,
        UUID clientId,
        String clientName
) {
}
