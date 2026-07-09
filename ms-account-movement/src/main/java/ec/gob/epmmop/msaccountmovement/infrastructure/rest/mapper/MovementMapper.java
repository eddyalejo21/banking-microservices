package ec.gob.epmmop.msaccountmovement.infrastructure.rest.mapper;

import ec.gob.epmmop.msaccountmovement.domain.model.Account;
import ec.gob.epmmop.msaccountmovement.domain.model.Movement;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementUpdateRequest;

public final class MovementMapper {

    private MovementMapper() {
    }

    public static Movement toEntity(MovementCreateRequest request, Account account) {
        Movement movement = new Movement();
        movement.setAccount(account);
        movement.setMovementDate(request.movementDate());
        movement.setMovementType(request.movementType());
        movement.setValue(request.value());
        return movement;
    }

    public static void updateEntity(Movement movement, MovementUpdateRequest request) {
        movement.setMovementDate(request.movementDate());
        movement.setMovementType(request.movementType());
        movement.setValue(request.value());
    }

    public static MovementResponse toResponse(Movement movement) {
        Account account = movement.getAccount();

        return new MovementResponse(
                movement.getMovementId(),
                movement.getMovementDate(),
                movement.getMovementType(),
                movement.getValue(),
                movement.getBalance(),
                account.getAccountId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getClientId(),
                account.getClientName()
        );
    }
}
