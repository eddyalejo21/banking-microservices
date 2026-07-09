package ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto;

import ec.gob.epmmop.msaccountmovement.domain.enums.AccountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountCreateRequest(

        @NotBlank(message = "El número de cuenta es obligatorio")
        @Size(max = 30, message = "El número de cuenta no puede superar 30 caracteres")
        String accountNumber,

        @NotNull(message = "El tipo de cuenta es obligatorio")
        AccountType accountType,

        @NotNull(message = "El saldo inicial es obligatorio")
        @DecimalMin(value = "0.00", message = "El saldo inicial no puede ser negativo")
        BigDecimal initialBalance,

        @NotNull(message = "El estado es obligatorio")
        Boolean active,

        @NotNull(message = "El identificador del cliente es obligatorio")
        UUID clientId
) {
}
