package ec.gob.epmmop.msaccountmovement.infrastructure.messaging.event;

import java.util.UUID;

public record ClientEvent(
        UUID clientId,
        String name,
        String identification,
        Boolean active,
        String eventType
) {
}
