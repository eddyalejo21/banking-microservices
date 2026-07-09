package ec.gob.epmmop.msclientperson.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class Person {

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "age")
    private Integer age;

    @Column(name = "identification", nullable = false, unique = true, length = 30)
    private String identification;

    @Column(name = "address", nullable = false, length = 180)
    private String address;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;
}
