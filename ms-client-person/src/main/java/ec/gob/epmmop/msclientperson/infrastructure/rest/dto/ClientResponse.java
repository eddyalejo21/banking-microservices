package ec.gob.epmmop.msclientperson.infrastructure.rest.dto;

import java.util.UUID;

public record ClientResponse(
        UUID clientId,
        String name,
        String gender,
        Integer age,
        String identification,
        String address,
        String phone,
        Boolean active
) {
}
