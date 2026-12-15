
package simpleerp.backend.client;

import simpleerp.backend.client.dto.ClientRequest;
import simpleerp.backend.client.dto.ClientResponse;
import simpleerp.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

//Classe service che gestisce le operazioni di business relative ai clienti
@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    // Recupera tutti i clienti
    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clientRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Recupera un cliente tramite ID
    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        Client client = getClientOrThrow(id);
        return toResponse(client);
    }

    // Crea un nuovo cliente
    public ClientResponse create(ClientRequest request) {
        Client client = new Client(
                request.name(),
                request.email(),
                request.phone()
        );

        Client savedClient = clientRepository.save(client);

        return toResponse(savedClient);
    }

    // Modifica un cliente esistente
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = getClientOrThrow(id);

        client.setName(request.name());
        client.setEmail(request.email());
        client.setPhone(request.phone());

        Client updatedClient = clientRepository.save(client);

        return toResponse(updatedClient);
    }

    // Elimina un cliente
    public void delete(Long id) {
        Client client = getClientOrThrow(id);
        clientRepository.delete(client);
    }

    private Client getClientOrThrow(Long id) {

        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente non trovato con ID: " + id
                ));
    }

    // Converte Entity in DTO
    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getEmail(),
                client.getPhone()
        );
    }



    /**
     * Cerca i clienti applicando filtri e paginazione.
     *
     * Se il nome è valorizzato, cerca per nome.
     * Altrimenti, se l'email è valorizzata, cerca per email.
     * Se nessun filtro è presente, restituisce tutti i clienti.
     */
    @Transactional(readOnly = true)
    public Page<ClientResponse> search(
            String name,
            String email,
            Pageable pageable) {

        Page<Client> clientsPage;

        // Ricerca per nome.
        if (name != null && !name.isBlank()) {

            clientsPage = clientRepository
                    .findByNameContainingIgnoreCase(name, pageable);

        }
        // Ricerca per email.
        else if (email != null && !email.isBlank()) {

            clientsPage = clientRepository
                    .findByEmailContainingIgnoreCase(email, pageable);

        }
        // Nessun filtro: recupera tutti i clienti.
        else {

            clientsPage = clientRepository.findAll(pageable);

        }

        // Converte ogni cliente in ClientResponse,
        // mantenendo le informazioni di paginazione.
        return clientsPage.map(this::toResponse);
    }

}
