package ec.gob.epmmop.msclientperson.infrastructure.messaging.publisher;

import ec.gob.epmmop.msclientperson.domain.model.Client;
import ec.gob.epmmop.msclientperson.infrastructure.messaging.config.RabbitClientConfig;
import ec.gob.epmmop.msclientperson.infrastructure.messaging.event.ClientEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishClientCreated(Client client) {
        ClientEvent event = new ClientEvent(
                client.getClientId(),
                client.getName(),
                client.getIdentification(),
                client.getActive(),
                "CLIENT_CREATED"
        );

        rabbitTemplate.convertAndSend(
                RabbitClientConfig.CLIENT_EXCHANGE,
                RabbitClientConfig.CLIENT_CREATED_ROUTING_KEY,
                event
        );
    }

    public void publishClientUpdated(Client client) {
        ClientEvent event = new ClientEvent(
                client.getClientId(),
                client.getName(),
                client.getIdentification(),
                client.getActive(),
                "CLIENT_UPDATED"
        );

        rabbitTemplate.convertAndSend(
                RabbitClientConfig.CLIENT_EXCHANGE,
                RabbitClientConfig.CLIENT_UPDATED_ROUTING_KEY,
                event
        );
    }
}
