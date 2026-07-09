package ec.gob.epmmop.msaccountmovement.domain.repository;

import ec.gob.epmmop.msaccountmovement.domain.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    boolean existsByAccountNumber(String accountNumber);

    Optional<Account> findByAccountNumber(String accountNumber);

    /*
    Este método es para los reportes solicitados
     */
    List<Account> findByClientId(UUID clientId);
}
