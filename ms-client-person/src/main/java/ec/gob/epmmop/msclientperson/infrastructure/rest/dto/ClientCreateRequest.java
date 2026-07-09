package ec.gob.epmmop.msclientperson.infrastructure.rest.dto;

import jakarta.validation.constraints.*;

public record ClientCreateRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
        String name,

        @Size(max = 20, message = "El género no puede superar 20 caracteres")
        String gender,

        @Min(value = 0, message = "La edad no puede ser negativa")
        @Max(value = 120, message = "La edad no puede ser mayor a 120")
        Integer age,

        @NotBlank(message = "La identificación es obligatoria")
        @Size(max = 30, message = "La identificación no puede superar 30 caracteres")
        String identification,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 180, message = "La dirección no puede superar 180 caracteres")
        String address,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 30, message = "El teléfono no puede superar 30 caracteres")
        String phone,

        @NotBlank(message = "La contraseña es obligatoria")
        String password,

        @NotNull(message = "El estado es obligatorio")
        Boolean active
) {
}
