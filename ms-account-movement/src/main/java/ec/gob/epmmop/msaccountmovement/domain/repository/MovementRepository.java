package ec.gob.epmmop.msaccountmovement.domain.repository;

import ec.gob.epmmop.msaccountmovement.domain.model.Movement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MovementRepository extends JpaRepository<Movement, UUID> {

    List<Movement> findByAccountAccountIdOrderByMovementDateAscCreatedAtAsc(UUID accountId);

    long countByAccountAccountId(UUID accountId);

    List<Movement> findByAccountClientIdAndMovementDateBetweenOrderByMovementDateAscCreatedAtAsc(
            UUID clientId,
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}
