package ec.gob.epmmop.msaccountmovement.application.service;

import ec.gob.epmmop.msaccountmovement.domain.model.Account;
import ec.gob.epmmop.msaccountmovement.domain.model.ClientProjection;
import ec.gob.epmmop.msaccountmovement.domain.repository.AccountRepository;
import ec.gob.epmmop.msaccountmovement.domain.repository.ClientProjectionRepository;
import ec.gob.epmmop.msaccountmovement.domain.repository.MovementRepository;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountUpdateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.mapper.AccountMapper;
import ec.gob.epmmop.msaccountmovement.shared.exception.BusinessException;
import ec.gob.epmmop.msaccountmovement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final MovementRepository movementRepository;

    private final ClientProjectionRepository clientProjectionRepository;

    @Transactional
    public AccountResponse create(AccountCreateRequest request) {
        if (accountRepository.existsByAccountNumber(request.accountNumber())) {
            throw new BusinessException("Ya existe una cuenta con el número: " + request.accountNumber());
        }

        ClientProjection clientProjection = clientProjectionRepository.findById(request.clientId())
                .orElseThrow(() -> new BusinessException(
                        "Cliente no sincronizado. Cree o actualice el cliente antes de crear la cuenta."
                ));

        if (Boolean.FALSE.equals(clientProjection.getActive())) {
            throw new BusinessException("No se puede crear una cuenta para un cliente inactivo");
        }

        Account account = AccountMapper.toEntity(request, clientProjection.getName());
        Account savedAccount = accountRepository.save(account);

        return AccountMapper.toResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findAll() {
        return accountRepository.findAll()
                .stream()
                .map(AccountMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse findById(UUID accountId) {
        Account account = findAccountById(accountId);
        return AccountMapper.toResponse(account);
    }

    @Transactional
    public AccountResponse update(UUID accountId, AccountUpdateRequest request) {
        Account account = findAccountById(accountId);

        AccountMapper.updateEntity(account, request);

        return AccountMapper.toResponse(accountRepository.save(account));
    }

    @Transactional
    public void delete(UUID accountId) {
        Account account = findAccountById(accountId);

        long movementsCount = movementRepository.countByAccountAccountId(accountId);

        if (movementsCount > 0) {
            throw new BusinessException("No se puede eliminar la cuenta porque tiene movimientos asociados");
        }

        accountRepository.delete(account);
    }

    private Account findAccountById(UUID accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + accountId));
    }
}
