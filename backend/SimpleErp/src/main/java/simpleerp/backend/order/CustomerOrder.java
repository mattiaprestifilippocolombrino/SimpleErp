package simpleerp.backend.order;



import simpleerp.backend.client.Client;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
Classe entity che modella un ordine cliente. Un ordine cliente contiene piu orderItems di prodotti. Un cliente puo avere n customer_orders.
Ha come attributi id, client id, data di ordine, stato dell'ordine, prezzo totale, e tiene traccia della lista degli orderItems collegati.
 */
@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

    private static final BigDecimal MAX_TOTAL_AMOUNT = new BigDecimal("9999999999.99");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>();

    public CustomerOrder() {
    }

    // Aggiunge una riga e collega l'ordine all'elemento.
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    // Rimuove una riga dall'ordine.
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    // Calcola il totale sommando tutte le righe.
    public void calculateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }

        if (total.compareTo(MAX_TOTAL_AMOUNT) > 0) {
            throw new IllegalArgumentException("Il totale dell'ordine non può superare 9.999.999.999,99");
        }

        this.totalAmount = total;
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}

