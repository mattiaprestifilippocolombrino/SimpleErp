package simpleerp.backend.client;

import simpleerp.backend.exception.GlobalExceptionHandler;
import simpleerp.backend.exception.ResourceNotFoundException;
import simpleerp.backend.client.dto.ClientRequest;
import simpleerp.backend.client.dto.ClientResponse;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ClientControllerTest {

    private MockMvc mockMvc;

    private ClientService clientService;

    @BeforeEach
    void setUp() {

        // Creiamo un ClientService simulato.
        clientService = mock(ClientService.class);

        // Creiamo il Controller utilizzando il Service simulato.
        ClientController clientController =
                new ClientController(clientService);

        // Configuriamo MockMvc per simulare le richieste HTTP.
        // Registriamo anche il gestore globale delle eccezioni.
        mockMvc = MockMvcBuilders
                .standaloneSetup(clientController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver()
                )
                .build();
    }

    /**
     * Verifica che GET /api/clients
     * restituisca tutti i clienti.
     */
    @Test
    void shouldReturnAllClients() throws Exception {

        // Prepariamo i clienti da restituire.
        List<ClientResponse> clients = List.of(
                new ClientResponse(
                        1L,
                        "Mario Rossi",
                        "mario@example.com",
                        "3331234567"
                ),
                new ClientResponse(
                        2L,
                        "Luca Bianchi",
                        "luca@example.com",
                        "3337654321"
                )
        );

        // Simuliamo la risposta del Service.
        when(clientService.search(
                isNull(),
                isNull(),
                any()
        )).thenReturn(new org.springframework.data.domain.PageImpl<>(
                clients,
                org.springframework.data.domain.PageRequest.of(0, 10),
                2
        ));

        // Eseguiamo la richiesta HTTP.
        mockMvc.perform(get("/api/clients"))

                // Verifichiamo lo status HTTP.
                .andExpect(status().isOk())

                // Verifichiamo che il JSON contenga due clienti.
                .andExpect(jsonPath("$.content.length()").value(2))

                // Verifichiamo i dati del primo cliente.
                .andExpect(jsonPath("$.content[0].name")
                        .value("Mario Rossi"))

                // Verifichiamo i dati del secondo cliente.
                .andExpect(jsonPath("$.content[1].name")
                        .value("Luca Bianchi"));

        // Verifichiamo che il Service sia stato chiamato.
        verify(clientService).search(isNull(), isNull(), any());
    }

    /**
     * Verifica che GET /api/clients/{id}
     * restituisca il cliente richiesto.
     */
    @Test
    void shouldReturnClientById() throws Exception {

        Long clientId = 1L;

        ClientResponse client = new ClientResponse(
                clientId,
                "Mario Rossi",
                "mario@example.com",
                "3331234567"
        );

        when(clientService.findById(clientId))
                .thenReturn(client);

        mockMvc.perform(get("/api/clients/{id}", clientId))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mario Rossi"))
                .andExpect(jsonPath("$.email")
                        .value("mario@example.com"));

        verify(clientService).findById(clientId);
    }

    /**
     * Verifica che POST /api/clients
     * crei un nuovo cliente.
     */
    @Test
    void shouldCreateClient() throws Exception {

        ClientResponse createdClient = new ClientResponse(
                1L,
                "Mario Rossi",
                "mario@example.com",
                "3331234567"
        );

        when(clientService.create(any(ClientRequest.class)))
                .thenReturn(createdClient);

        String requestBody = """
                {
                    "name": "Mario Rossi",
                    "email": "mario@example.com",
                    "phone": "3331234567"
                }
                """;

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mario Rossi"))
                .andExpect(jsonPath("$.email")
                        .value("mario@example.com"));

        verify(clientService).create(any(ClientRequest.class));
    }

    /**
     * Verifica che PUT /api/clients/{id}
     * modifichi un cliente esistente.
     */
    @Test
    void shouldUpdateClient() throws Exception {

        Long clientId = 1L;

        ClientResponse updatedClient = new ClientResponse(
                clientId,
                "Mario Rossi",
                "mario.nuovo@example.com",
                "3337654321"
        );

        when(clientService.update(
                eq(clientId),
                any(ClientRequest.class)
        )).thenReturn(updatedClient);

        String requestBody = """
                {
                    "name": "Mario Rossi",
                    "email": "mario.nuovo@example.com",
                    "phone": "3337654321"
                }
                """;

        mockMvc.perform(put("/api/clients/{id}", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email")
                        .value("mario.nuovo@example.com"));

        verify(clientService).update(
                eq(clientId),
                any(ClientRequest.class)
        );
    }

    /**
     * Verifica che DELETE /api/clients/{id}
     * elimini il cliente.
     */
    @Test
    void shouldDeleteClient() throws Exception {

        Long clientId = 1L;

        doNothing().when(clientService).delete(clientId);

        mockMvc.perform(delete("/api/clients/{id}", clientId))

                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(clientService).delete(clientId);
    }

    /**
     * Verifica che un cliente inesistente
     * restituisca HTTP 404.
     */
    @Test
    void shouldReturn404WhenClientDoesNotExist() throws Exception {

        Long clientId = 999L;

        when(clientService.findById(clientId))
                .thenThrow(new ResourceNotFoundException(
                        "Cliente non trovato con ID: " + clientId
                ));

        mockMvc.perform(get("/api/clients/{id}", clientId))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Cliente non trovato con ID: 999"));

        verify(clientService).findById(clientId);
    }
}

