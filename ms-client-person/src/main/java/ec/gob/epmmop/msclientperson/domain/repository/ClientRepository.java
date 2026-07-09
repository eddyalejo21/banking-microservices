package ec.gob.epmmop.msclientperson.domain.repository;

import ec.gob.epmmop.msclientperson.domain.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    boolean existsByIdentification(String identification);

    Optional<Client> findByIdentification(String identification);
}
