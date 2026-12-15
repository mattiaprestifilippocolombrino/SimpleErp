package simpleerp.backend.client;


import simpleerp.backend.exception.ResourceNotFoundException;
import simpleerp.backend.client.dto.ClientRequest;
import simpleerp.backend.client.dto.ClientResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientServiceTest {

    private ClientRepository clientRepository;
    private ClientService clientService;

    // Prepariamo gli oggetti necessari prima di ogni test.
    @BeforeEach
    void setUp() {

        // Creiamo un Repository simulato, senza collegarci a PostgreSQL.
        clientRepository = mock(ClientRepository.class);

        // Creiamo il Service utilizzando il Repository simulato.
        clientService = new ClientService(clientRepository);
    }

    /**
     * Verifica che il Service crei correttamente un cliente.
     */
    @Test
    void shouldCreateClient() {

        // Dati in ingresso.
        ClientRequest request = new ClientRequest(
                "Mario Rossi",
                "mario@example.com",
                "3331234567"
        );

        // Simuliamo il salvataggio nel Repository.
        // Restituiamo lo stesso oggetto ricevuto.
        when(clientRepository.save(any(Client.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Eseguiamo il metodo da testare.
        ClientResponse response = clientService.create(request);

        // Verifichiamo i dati restituiti.
        assertEquals("Mario Rossi", response.name());
        assertEquals("mario@example.com", response.email());
        assertEquals("3331234567", response.phone());

        // Verifichiamo che il Repository sia stato utilizzato.
        verify(clientRepository).save(any(Client.class));
    }

    /**
     * Verifica che il Service recuperi un cliente esistente.
     */
    @Test
    void shouldFindClientById() {

        Long clientId = 1L;

        Client existingClient = new Client(
                "Mario Rossi",
                "mario@example.com",
                "3331234567"
        );

        // Simuliamo la presenza del cliente nel database.
        when(clientRepository.findById(clientId))
                .thenReturn(Optional.of(existingClient));

        // Eseguiamo la ricerca.
        ClientResponse response = clientService.findById(clientId);

        // Verifichiamo il risultato.
        assertEquals("Mario Rossi", response.name());
        assertEquals("mario@example.com", response.email());

        verify(clientRepository).findById(clientId);
    }

    /**
     * Verifica che venga generata un'eccezione
     * quando il cliente richiesto non esiste.
     */
    @Test
    void shouldThrowExceptionWhenClientDoesNotExist() {

        Long clientId = 999L;

        // Simuliamo un cliente non presente nel database.
        when(clientRepository.findById(clientId))
                .thenReturn(Optional.empty());

        // Verifichiamo che venga generata l'eccezione prevista.
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> clientService.findById(clientId)
        );

        // Verifichiamo anche il messaggio dell'errore.
        assertEquals(
                "Cliente non trovato con ID: 999",
                exception.getMessage()
        );
    }

    /**
     * Verifica che il Service restituisca tutti i clienti.
     */
    @Test
    void shouldFindAllClients() {

        // Prepariamo alcuni clienti di esempio.
        Client firstClient = new Client(
                "Mario Rossi",
                "mario@example.com",
                "3331234567"
        );

        Client secondClient = new Client(
                "Luca Bianchi",
                "luca@example.com",
                "3337654321"
        );

        List<Client> clients = List.of(firstClient, secondClient);

        // Simuliamo il risultato del Repository.
        when(clientRepository.findAll()).thenReturn(clients);

        // Recuperiamo tutti i clienti.
        List<ClientResponse> responses = clientService.findAll();

        // Verifichiamo il numero di risultati.
        assertEquals(2, responses.size());

        // Verifichiamo i dati restituiti.
        assertEquals("Mario Rossi", responses.get(0).name());
        assertEquals("Luca Bianchi", responses.get(1).name());

        verify(clientRepository).findAll();
    }

    /**
     * Verifica la ricerca paginata dei clienti.
     */
    @Test
    void shouldSearchClientsWithPagination() {

        Client client = new Client(
                "Mario Rossi",
                "mario@example.com",
                "3331234567"
        );

        PageRequest pageable = PageRequest.of(0, 10);

        Page<Client> clientPage = new PageImpl<>(
                List.of(client),
                pageable,
                1
        );

        // Simuliamo il risultato della ricerca.
        when(clientRepository.findByNameContainingIgnoreCase(
                "Mario", pageable
        )).thenReturn(clientPage);

        // Eseguiamo la ricerca.
        Page<ClientResponse> responsePage =
                clientService.search("Mario", null, pageable);

        // Verifichiamo i risultati.
        assertEquals(1, responsePage.getTotalElements());
        assertEquals("Mario Rossi", responsePage.getContent().get(0).name());

        verify(clientRepository)
                .findByNameContainingIgnoreCase("Mario", pageable);
    }
}
