package ec.gob.epmmop.msaccountmovement.infrastructure.messaging.consumer;

import ec.gob.epmmop.msaccountmovement.domain.model.ClientProjection;
import ec.gob.epmmop.msaccountmovement.domain.repository.ClientProjectionRepository;
import ec.gob.epmmop.msaccountmovement.infrastructure.messaging.config.RabbitClientConsumerConfig;
import ec.gob.epmmop.msaccountmovement.infrastructure.messaging.event.ClientEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ClientEventConsumer {

    private final ClientProjectionRepository clientProjectionRepository;

    @Transactional
    @RabbitListener(queues = RabbitClientConsumerConfig.CLIENT_QUEUE)
    public void consume(ClientEvent event) {
        ClientProjection projection = clientProjectionRepository
                .findById(event.clientId())
                .orElseGet(ClientProjection::new);

        projection.setClientId(event.clientId());
        projection.setName(event.name());
        projection.setIdentification(event.identification());
        projection.setActive(event.active());

        clientProjectionRepository.save(projection);
    }
}
