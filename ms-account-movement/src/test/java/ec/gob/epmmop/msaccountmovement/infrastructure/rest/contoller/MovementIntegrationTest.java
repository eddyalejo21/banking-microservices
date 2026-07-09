package ec.gob.epmmop.msaccountmovement.infrastructure.rest.contoller;

import ec.gob.epmmop.msaccountmovement.domain.enums.AccountType;
import ec.gob.epmmop.msaccountmovement.domain.enums.MovementType;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.AccountResponse;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementCreateRequest;
import ec.gob.epmmop.msaccountmovement.infrastructure.rest.dto.MovementResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovementIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("banking_accounts_test")
            .withUsername("test_user")
            .withPassword("test_pass");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Debe crear cuenta, registrar movimiento y actualizar saldo disponible")
    void shouldCreateMovementAndUpdateAccountBalance() {
        UUID clientId = UUID.randomUUID();

        AccountCreateRequest accountRequest = new AccountCreateRequest(
                "478758",
                AccountType.AHORRO,
                new BigDecimal("2000.00"),
                true,
                clientId
        );

        ResponseEntity<AccountResponse> accountResponse = restTemplate.postForEntity(
                baseUrl("/cuentas"),
                accountRequest,
                AccountResponse.class
        );

        assertThat(accountResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(accountResponse.getBody()).isNotNull();

        UUID accountId = accountResponse.getBody().accountId();

        MovementCreateRequest movementRequest = new MovementCreateRequest(
                accountId,
                LocalDateTime.of(2026, 7, 9, 10, 0),
                MovementType.RETIRO,
                new BigDecimal("-575.00")
        );

        ResponseEntity<MovementResponse> movementResponse = restTemplate.postForEntity(
                baseUrl("/movimientos"),
                movementRequest,
                MovementResponse.class
        );

        assertThat(movementResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(movementResponse.getBody()).isNotNull();
        assertThat(movementResponse.getBody().value()).isEqualByComparingTo("-575.00");
        assertThat(movementResponse.getBody().balance()).isEqualByComparingTo("1425.00");

        ResponseEntity<AccountResponse> updatedAccountResponse = restTemplate.getForEntity(
                baseUrl("/cuentas/" + accountId),
                AccountResponse.class
        );

        assertThat(updatedAccountResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updatedAccountResponse.getBody()).isNotNull();
        assertThat(updatedAccountResponse.getBody().currentBalance()).isEqualByComparingTo("1425.00");
    }

    @Test
    @DisplayName("Debe rechazar un retiro cuando el saldo no está disponible")
    void shouldRejectMovementWhenBalanceIsNotAvailable() {
        UUID clientId = UUID.randomUUID();

        AccountCreateRequest accountRequest = new AccountCreateRequest(
                "999001",
                AccountType.AHORRO,
                new BigDecimal("100.00"),
                true,
                clientId
        );

        ResponseEntity<AccountResponse> accountResponse = restTemplate.postForEntity(
                baseUrl("/cuentas"),
                accountRequest,
                AccountResponse.class
        );

        assertThat(accountResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(accountResponse.getBody()).isNotNull();

        MovementCreateRequest movementRequest = new MovementCreateRequest(
                accountResponse.getBody().accountId(),
                LocalDateTime.of(2026, 7, 9, 11, 0),
                MovementType.RETIRO,
                new BigDecimal("-500.00")
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<MovementCreateRequest> requestEntity = new HttpEntity<>(movementRequest, headers);

        ResponseEntity<Map<String, Object>> movementResponse = restTemplate.exchange(
                baseUrl("/movimientos"),
                HttpMethod.POST,
                requestEntity,
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(movementResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(movementResponse.getBody()).isNotNull();
        assertThat(movementResponse.getBody().get("messages").toString())
                .contains("Saldo no disponible");
    }

    private String baseUrl(String path) {
        return "http://localhost:" + port + "/api" + path;
    }
}
