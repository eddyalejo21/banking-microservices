package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AccountStatementResponse(
        UUID clientId,
        String clientName,
        LocalDate startDate,
        LocalDate endDate,
        List<AccountStatementAccountResponse> accounts
) {
}
