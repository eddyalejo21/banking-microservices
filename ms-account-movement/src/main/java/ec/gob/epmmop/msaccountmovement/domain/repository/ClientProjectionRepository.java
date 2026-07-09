package ec.gob.epmmop.msaccountmovement.domain.repository;

import ec.gob.epmmop.msaccountmovement.domain.model.ClientProjection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClientProjectionRepository extends JpaRepository<ClientProjection, UUID> {
}
