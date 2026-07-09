package ec.gob.epmmop.msaccountmovement.application.service;

import ec.gob.epmmop.msaccountmovement.domain.model.Account;
import ec.gob.epmmop.msaccountmovement.domain.model.Movement;
import ec.gob.epmmop.msaccountmovement.domain.repository.AccountRepository;
import ec.gob.epmmop.msaccountmovement.domain.repository.MovementRepository;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountStatementAccountResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountStatementMovementResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountStatementResponse;
import ec.gob.epmmop.msaccountmovement.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final AccountRepository accountRepository;
    private final MovementRepository movementRepository;

    @Transactional(readOnly = true)
    public AccountStatementResponse getAccountStatement(
            UUID clientId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);

        List<Account> accounts = accountRepository.findByClientId(clientId);

        if (accounts.isEmpty()) {
            throw new BusinessException("El cliente no tiene cuentas asociadas");
        }

        String clientName = accounts.getFirst().getClientName();

        List<Movement> movements = movementRepository
                .findByAccountClientIdAndMovementDateBetweenOrderByMovementDateAscCreatedAtAsc(
                        clientId,
                        startDate.atStartOfDay(),
                        endDate.atTime(LocalTime.MAX)
                );

        Map<UUID, List<Movement>> movementsByAccountId = movements.stream()
                .collect(Collectors.groupingBy(movement -> movement.getAccount().getAccountId()));

        List<AccountStatementAccountResponse> accountResponses = accounts.stream()
                .map(account -> toAccountStatementAccountResponse(
                        account,
                        movementsByAccountId.getOrDefault(account.getAccountId(), List.of())
                ))
                .toList();

        return new AccountStatementResponse(
                clientId,
                clientName,
                startDate,
                endDate,
                accountResponses
        );
    }

    private AccountStatementAccountResponse toAccountStatementAccountResponse(
            Account account,
            List<Movement> movements
    ) {
        List<AccountStatementMovementResponse> movementResponses = movements.stream()
                .map(this::toAccountStatementMovementResponse)
                .toList();

        return new AccountStatementAccountResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getInitialBalance(),
                account.getCurrentBalance(),
                account.getActive(),
                movementResponses
        );
    }

    private AccountStatementMovementResponse toAccountStatementMovementResponse(Movement movement) {
        return new AccountStatementMovementResponse(
                movement.getMovementId(),
                movement.getMovementDate(),
                movement.getMovementType(),
                movement.getValue(),
                movement.getBalance()
        );
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessException("La fecha inicial no puede ser mayor a la fecha final");
        }
    }
}
