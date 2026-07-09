package ec.gob.epmmop.msclientperson.infrastructure.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.gob.epmmop.msclientperson.application.service.ClientService;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientCreateRequest;
import ec.gob.epmmop.msclientperson.infrastructure.rest.dto.ClientResponse;
import ec.gob.epmmop.msclientperson.shared.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
@Import(GlobalExceptionHandler.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClientService clientService;

    @Test
    @DisplayName("POST /clientes debe crear un cliente y retornar 201")
    void shouldCreateClient() throws Exception {
        UUID clientId = UUID.randomUUID();

        ClientCreateRequest request = new ClientCreateRequest(
                "Eddy Trejo",
                "Masculino",
                36,
                "1714985627",
                "\"Juan Torres Oe2-469 y Jipijapa\"",
                "\"0998828802\"",
                "1234",
                true
        );

        ClientResponse response = new ClientResponse(
                clientId,
                "Eddy Trejo",
                "Masculino",
                36,
                "1714985627",
                "\"Juan Torres Oe2-469 y Jipijapa\"",
                "\"0998828802\"",
                true
        );

        Mockito.when(clientService.create(any(ClientCreateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientId").value(clientId.toString()))
                .andExpect(jsonPath("$.name").value("Eddy Trejo"))
                .andExpect(jsonPath("$.identification").value("1714985627"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("GET /clientes debe retornar la lista de clientes")
    void shouldFindAllClients() throws Exception {
        List<ClientResponse> clients = List.of(
                new ClientResponse(
                        UUID.randomUUID(),
                        "Eddy Trejo",
                        "Masculino",
                        36,
                        "1714985627",
                        "\"Juan Torres Oe2-469 y Jipijapa\"",
                        "\"0998828802\"",
                        true
                ),
                new ClientResponse(
                        UUID.randomUUID(),
                        "Marianela Montalvo",
                        "Femenino",
                        30,
                        "0203040506",
                        "Amazonas y NNUU",
                        "097548965",
                        true
                )
        );

        Mockito.when(clientService.findAll()).thenReturn(clients);

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Eddy Trejo"))
                .andExpect(jsonPath("$[1].name").value("Marianela Montalvo"));
    }
}
