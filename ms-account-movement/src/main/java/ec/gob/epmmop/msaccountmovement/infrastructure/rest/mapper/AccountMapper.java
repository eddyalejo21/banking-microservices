package ec.gob.epmmop.msaccountmovement.infrastructure.rest.mapper;

import ec.gob.epmmop.msaccountmovement.domain.model.Account;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountUpdateRequest;

public final class AccountMapper {

    private AccountMapper() {
    }

    public static Account toEntity(AccountCreateRequest request, String clientName) {
        Account account = new Account();
        account.setAccountNumber(request.accountNumber());
        account.setAccountType(request.accountType());
        account.setInitialBalance(request.initialBalance());
        account.setCurrentBalance(request.initialBalance());
        account.setActive(request.active());
        account.setClientId(request.clientId());
        account.setClientName(clientName);
        return account;
    }

    public static void updateEntity(Account account, AccountUpdateRequest request) {
        account.setAccountType(request.accountType());
        account.setActive(request.active());
        account.setClientId(request.clientId());
        account.setClientName(request.clientName());
    }

    public static AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getInitialBalance(),
                account.getCurrentBalance(),
                account.getActive(),
                account.getClientId(),
                account.getClientName()
        );
    }
}
