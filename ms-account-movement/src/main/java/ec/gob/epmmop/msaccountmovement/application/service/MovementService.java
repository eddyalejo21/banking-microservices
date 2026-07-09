package ec.gob.epmmop.msaccountmovement.application.service;

import ec.gob.epmmop.msaccountmovement.domain.model.Account;
import ec.gob.epmmop.msaccountmovement.domain.model.Movement;
import ec.gob.epmmop.msaccountmovement.domain.repository.AccountRepository;
import ec.gob.epmmop.msaccountmovement.domain.repository.MovementRepository;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementUpdateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.mapper.MovementMapper;
import ec.gob.epmmop.msaccountmovement.shared.exception.BusinessException;
import ec.gob.epmmop.msaccountmovement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MovementService {

    private final MovementRepository movementRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public MovementResponse create(MovementCreateRequest request) {
        Account account = findAccountById(request.accountId());

        BigDecimal movementValue = request.value();

        if (movementValue == null) {
            throw new BusinessException("El valor del movimiento es obligatorio");
        }

        if (movementValue.compareTo(BigDecimal.ZERO) == 0) {
            throw new BusinessException("El valor del movimiento debe ser diferente de cero");
        }

        BigDecimal newBalance = account.getCurrentBalance().add(movementValue);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Saldo no disponible");
        }

        Movement movement = MovementMapper.toEntity(request, account);
        movement.setBalance(newBalance);

        account.setCurrentBalance(newBalance);

        Movement savedMovement = movementRepository.save(movement);
        accountRepository.save(account);

        return MovementMapper.toResponse(savedMovement);
    }

    @Transactional(readOnly = true)
    public List<MovementResponse> findAll() {
        return movementRepository.findAll()
                .stream()
                .map(MovementMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MovementResponse findById(UUID movementId) {
        Movement movement = findMovementById(movementId);
        return MovementMapper.toResponse(movement);
    }

    @Transactional
    public MovementResponse update(UUID movementId, MovementUpdateRequest request) {
        Movement movement = findMovementById(movementId);
        UUID accountId = movement.getAccount().getAccountId();

        MovementMapper.updateEntity(movement, request);
        movementRepository.save(movement);

        recalculateAccountBalance(accountId);

        Movement updatedMovement = findMovementById(movementId);

        return MovementMapper.toResponse(updatedMovement);
    }

    @Transactional
    public void delete(UUID movementId) {
        Movement movement = findMovementById(movementId);
        UUID accountId = movement.getAccount().getAccountId();

        movementRepository.delete(movement);
        movementRepository.flush();

        recalculateAccountBalance(accountId);
    }

    private void recalculateAccountBalance(UUID accountId) {
        Account account = findAccountById(accountId);

        List<Movement> movements = movementRepository
                .findByAccountAccountIdOrderByMovementDateAscCreatedAtAsc(accountId);

        BigDecimal runningBalance = account.getInitialBalance();

        for (Movement movement : movements) {
            runningBalance = runningBalance.add(movement.getValue());

            if (runningBalance.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Saldo no disponible");
            }

            movement.setBalance(runningBalance);
        }

        account.setCurrentBalance(runningBalance);

        movementRepository.saveAll(movements);
        accountRepository.save(account);
    }

    private Account findAccountById(UUID accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + accountId));
    }

    private Movement findMovementById(UUID movementId) {
        return movementRepository.findById(movementId)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id: " + movementId));
    }
}
