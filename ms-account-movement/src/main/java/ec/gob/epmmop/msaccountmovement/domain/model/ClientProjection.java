package ec.gob.epmmop.msaccountmovement.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "client_projections")
public class ClientProjection {

    @Id
    @Column(name = "client_id", nullable = false, updatable = false)
    private UUID clientId;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "identification", nullable = false, length = 30)
    private String identification;

    @Column(name = "active", nullable = false)
    private Boolean active;
}
