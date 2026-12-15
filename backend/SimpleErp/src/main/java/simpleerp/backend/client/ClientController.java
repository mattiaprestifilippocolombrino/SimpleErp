
package simpleerp.backend.client;

import simpleerp.backend.client.dto.ClientRequest;
import simpleerp.backend.client.dto.ClientResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;



/*
Classe controller che fornisce gli endpoint per accedere alle funzioni CRUD relative ai clienti.
 */
@Tag(
        name = "Clients",
        description = "API per la gestione dei clienti"
)
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }


    /**
     * Recupera i clienti applicando eventuali filtri e paginazione.
     *
     * Esempi:
     * GET /api/clients
     * GET /api/clients?name=Mario
     * GET /api/clients?email=gmail
     * GET /api/clients?page=0&size=10
     */
    //Funzione che recupera i clienti usando filtri su nome, email e paginazione.
    @GetMapping
    @Operation(
            summary = "Cerca clienti",
            description = "Restituisce i clienti con filtri, paginazione e ordinamento."
    )
    public ResponseEntity<Page<ClientResponse>> searchClients(

            @RequestParam(required = false)
            String name,

            @RequestParam(required = false)
            String email,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "name")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction

    ) {

        // Verifichiamo che la pagina e la dimensione siano valide.
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Pagina o dimensione non valida."
            );
        }

        // Consentiamo l'ordinamento soltanto per proprietà conosciute.
        if (!List.of("id", "name", "email", "phone").contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Campo di ordinamento non valido."
            );
        }

        // Verifichiamo la direzione dell'ordinamento.
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Direzione di ordinamento non valida."
            );
        }

        // Costruiamo le informazioni di paginazione.
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        // Richiediamo i clienti al Service.
        Page<ClientResponse> clientsPage =
                clientService.search(name, email, pageable);

        return ResponseEntity.ok(clientsPage);
    }




    @Operation(
            summary = "Recupera un clienti per id",
            description = "Recupera un clienti per id."
    )
    // GET /api/clients/{id}
    // Funzione che ricerca un cliente per id
    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.findById(id));
    }

    @Operation(
            summary = "Crea i dati di un cliente",
            description = "Crea i dati di un cliente"
    )
    //Funzione che crea un cliente
    // POST /api/clients
    @PostMapping
    public ResponseEntity<ClientResponse> create(
            @Valid @RequestBody ClientRequest request) {

        ClientResponse response = clientService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Aggiorna i dati di un cliente",
            description = "Aggiorna i dati di un cliente"
    )
    // PUT /api/clients/{id}
    //Funzione che aggiorna un cliente
    @PutMapping("/{id}")
    public ResponseEntity<ClientResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequest request) {

        return ResponseEntity.ok(clientService.update(id, request));
    }

    @Operation(
            summary = "Elimina i dati di un cliente",
            description = "Elimina i dati di un cliente"
    )
    // DELETE /api/clients/{id}
    //Funzione che elimina un cliente
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
