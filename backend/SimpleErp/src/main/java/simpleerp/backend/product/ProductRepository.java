package simpleerp.backend.product;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Cerca i prodotti il cui nome contiene il testo indicato.
    // La ricerca non distingue tra maiuscole e minuscole.
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Cerca un prodotto tramite il suo codice identificativo.
    Page<Product> findBySkuContainingIgnoreCase(String sku, Pageable pageable);
    // Recupera un prodotto bloccando la riga nel database.
// Evita che due ordini consumino contemporaneamente le stesse scorte.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
