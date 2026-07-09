package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import ec.gob.epmmop.msaccountmovement.domain.enums.AccountType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AccountUpdateRequest(

        @NotNull(message = "El tipo de cuenta es obligatorio")
        AccountType accountType,

        @NotNull(message = "El estado es obligatorio")
        Boolean active,

        @NotNull(message = "El identificador del cliente es obligatorio")
        UUID clientId,

        @Size(max = 120, message = "El nombre del cliente no puede superar 120 caracteres")
        String clientName
) {
}
