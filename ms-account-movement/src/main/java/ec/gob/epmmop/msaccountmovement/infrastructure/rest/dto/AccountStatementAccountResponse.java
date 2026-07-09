package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import ec.gob.epmmop.msaccountmovement.domain.enums.AccountType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AccountStatementAccountResponse(
        UUID accountId,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        Boolean active,
        List<AccountStatementMovementResponse> movements
) {
}
