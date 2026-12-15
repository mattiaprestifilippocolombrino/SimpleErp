package simpleerp.backend.order;


import simpleerp.backend.product.Product;

import jakarta.persistence.*;
import java.math.BigDecimal;

/*
Classe entity che modella un unità di ordine, all'interno dell'ordine totale del cliente. Un ordine ha n order_items. Un prodotto ha n order_items.
Abbiamo id, prodotto ordinato, ordine cliente a cui è riferito, qta ordinata, prezzo per unita.
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    public OrderItem() {
    }

    public OrderItem(
            Product product,
            Integer quantity,
            BigDecimal unitPrice
    ) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    //Per ottenere il totale moltiplica il prezzo per unita per la qta.
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public CustomerOrder getOrder() {
        return order;
    }

    public void setOrder(CustomerOrder order) {
        this.order = order;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
