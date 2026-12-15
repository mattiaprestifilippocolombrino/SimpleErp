package simpleerp.backend.client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {

    // Cerca i clienti il cui nome contiene il testo indicato.
    Page<Client> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    // Cerca i clienti la cui email contiene il testo indicato.
    Page<Client> findByEmailContainingIgnoreCase(
            String email,
            Pageable pageable
    );

}
