package ec.gob.epmmop.msclientperson.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClientTest {

    @Test
    void shouldCreateClientWithPersonData() {
        Client client = new Client();

        client.setName("Jose Lema");
        client.setGender("Masculino");
        client.setAge(35);
        client.setIdentification("0102030405");
        client.setAddress("Otavalo sn y principal");
        client.setPhone("098254785");
        client.setPassword("1234");
        client.setActive(true);

        assertThat(client.getName()).isEqualTo("Jose Lema");
        assertThat(client.getGender()).isEqualTo("Masculino");
        assertThat(client.getAge()).isEqualTo(35);
        assertThat(client.getIdentification()).isEqualTo("0102030405");
        assertThat(client.getAddress()).isEqualTo("Otavalo sn y principal");
        assertThat(client.getPhone()).isEqualTo("098254785");
        assertThat(client.getPassword()).isEqualTo("1234");
        assertThat(client.getActive()).isTrue();
    }

    @Test
    void shouldBeInstanceOfPersonBecauseClientExtendsPerson() {
        Client client = new Client();

        assertThat(client).isInstanceOf(Person.class);
    }
}
