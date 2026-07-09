package ec.gob.epmmop.msaccountmovement.infrastructure.rest.controller;

import ec.gob.epmmop.msaccountmovement.application.service.AccountService;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody AccountCreateRequest request) {
        return accountService.create(request);
    }

    @GetMapping
    public List<AccountResponse> findAll() {
        return accountService.findAll();
    }

    @GetMapping("/{accountId}")
    public AccountResponse findById(@PathVariable UUID accountId) {
        return accountService.findById(accountId);
    }

    @PutMapping("/{accountId}")
    public AccountResponse update(
            @PathVariable UUID accountId,
            @Valid @RequestBody AccountUpdateRequest request
    ) {
        return accountService.update(accountId, request);
    }

    @DeleteMapping("/{accountId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID accountId) {
        accountService.delete(accountId);
    }
}
