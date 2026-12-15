package simpleerp.backend.order;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;


public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    // Recupera gli ordini appartenenti a un determinato cliente.
    Page<CustomerOrder> findByClient_Id(Long clientId, Pageable pageable);
    // Recupera un ordine bloccando la riga nel database.
// Evita che due richieste modifichino contemporaneamente lo stesso ordine.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM CustomerOrder o WHERE o.id = :id")
    Optional<CustomerOrder> findByIdForUpdate(@Param("id") Long id);
}
