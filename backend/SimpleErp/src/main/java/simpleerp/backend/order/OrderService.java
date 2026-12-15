
package simpleerp.backend.order;

import simpleerp.backend.client.Client;
import simpleerp.backend.client.ClientRepository;
import simpleerp.backend.product.Product;
import simpleerp.backend.product.ProductRepository;

import simpleerp.backend.order.dto.OrderRequest;
import simpleerp.backend.order.dto.OrderItemRequest;
import simpleerp.backend.order.dto.OrderResponse;
import simpleerp.backend.order.dto.OrderItemResponse;

import simpleerp.backend.exception.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
Service che gestisce le operazioni di business relative agli ordini
 */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            ClientRepository clientRepository,
            ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
    }

    // Recupera tutti gli ordini con paginazione.
    @Transactional(readOnly = true)
    public Page<OrderResponse> findAll(Pageable pageable) {

        Page<CustomerOrder> ordersPage = orderRepository.findAll(pageable);

        return convertPageToResponse(ordersPage);
    }

    // Recupera un ordine tramite ID.
    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {

        CustomerOrder order = getOrderOrThrow(id);

        return convertToResponse(order);
    }

    // Recupera gli ordini di un determinato cliente.
    @Transactional(readOnly = true)
    public Page<OrderResponse> findByClient(
            Long clientId,
            Pageable pageable
    ) {

        getClientOrThrow(clientId);

        Page<CustomerOrder> ordersPage =
                orderRepository.findByClient_Id(clientId, pageable);

        return convertPageToResponse(ordersPage);
    }

    // Crea un nuovo ordine in stato PENDING. Ricerca il cliente che effettua l'ordine.
    /*
    Imposta nel CustomerOrder il cliente, la data now e lo stato pending. Per ogni orderItem contenuto nella lista di prodotti da ordinare
    lo aggiunge a un set degli id da ordinare, poi ricerca nel deb il prodotto, crea l'oggetto OrderItem e
    lo inserisce nell'oggetto CustomerOrder creato. Si calcola il prezzo totale dell'ordine
    e poi si salva l'ordine nel db
     */
    public OrderResponse create(OrderRequest request) {

        Client client = getClientOrThrow(request.clientId());

        CustomerOrder order = new CustomerOrder();

        order.setClient(client);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        Set<Long> productIds = new HashSet<>();
        for (OrderItemRequest itemRequest : request.items()) {
            if (!productIds.add(itemRequest.productId())) {
                throw new IllegalArgumentException(
                        "Il prodotto con ID " + itemRequest.productId() + " compare in più righe"
                );
            }

            Product product = getProductOrThrow(itemRequest.productId());

            if (product.getActive() == null || !product.getActive()) {
                throw new IllegalArgumentException(
                        "Il prodotto " + product.getName() + " non è attivo"
                );
            }

            if (itemRequest.quantity() == null || itemRequest.quantity() <= 0) {
                throw new IllegalArgumentException(
                        "La quantità deve essere maggiore di zero"
                );
            }

            OrderItem item = new OrderItem(
                    product,
                    itemRequest.quantity(),
                    product.getPrice()
            );

            order.addItem(item);
        }

        order.calculateTotal();

        CustomerOrder savedOrder = orderRepository.save(order);

        return convertToResponse(savedOrder);
    }

    // Conferma un ordine e aggiorna le quantità di magazzino.
    /*
    Recupera il customerOrder per id. Per ogni prodotto dell'ordine, se la qta è disponibile, aggiorna lo stock in magazzino.
     */
    public OrderResponse confirm(Long id) {

        // Blocchiamo l'ordine per evitare conferme contemporanee.
        CustomerOrder order = getOrderForUpdate(id);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException(
                    "È possibile confermare solamente un ordine PENDING"
            );
        }

        // Sommiamo le quantità richieste per ogni prodotto.
        // TreeMap mantiene gli ID ordinati, riducendo il rischio di deadlock.
        Map<Long, Long> quantityByProductId = new java.util.TreeMap<>();

        for (OrderItem item : order.getItems()) {

            Long productId = item.getProduct().getId();

            quantityByProductId.put(
                    productId,
                    quantityByProductId.getOrDefault(productId, 0L)
                            + item.getQuantity()
            );
        }

        // Recuperiamo e blocchiamo tutti i prodotti coinvolti.
        Map<Long, Product> productsById = new LinkedHashMap<>();

        for (Long productId : quantityByProductId.keySet()) {

            Product product = getProductForUpdate(productId);

            if (product.getActive() == null || !product.getActive()) {
                throw new IllegalArgumentException(
                        "Il prodotto " + product.getName() + " non è attivo"
                );
            }

            Long requestedQuantity = quantityByProductId.get(productId);

            if (product.getStockQuantity() == null
                    || product.getStockQuantity() < requestedQuantity) {

                throw new IllegalArgumentException(
                        "Scorte insufficienti per il prodotto: "
                                + product.getName()
                );
            }

            productsById.put(productId, product);
        }

        // Solo dopo aver verificato tutti i prodotti aggiorniamo le scorte.
        for (Long productId : quantityByProductId.keySet()) {

            Product product = productsById.get(productId);

            int requestedQuantity = Math.toIntExact(
                    quantityByProductId.get(productId)
            );

            int remainingStock = product.getStockQuantity() - requestedQuantity;

            product.setStockQuantity(remainingStock);

            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CONFIRMED);

        CustomerOrder updatedOrder = orderRepository.save(order);

        return convertToResponse(updatedOrder);
    }



    // Annulla un ordine e, se necessario, ripristina le scorte.
    // Annulla un ordine e, se necessario, ripristina le scorte.
    public OrderResponse cancel(Long id) {

        // Blocchiamo l'ordine per impedire annullamenti contemporanei.
        CustomerOrder order = getOrderForUpdate(id);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "L'ordine è già stato annullato"
            );
        }

        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED) {

            throw new IllegalArgumentException(
                    "Non è possibile annullare un ordine già spedito o consegnato"
            );
        }

        // Se l'ordine era confermato, ripristiniamo le quantità.
        if (order.getStatus() == OrderStatus.CONFIRMED) {

            // Blocchiamo i prodotti in ordine crescente di ID.
            Set<Long> productIds = new java.util.TreeSet<>();

            for (OrderItem item : order.getItems()) {
                productIds.add(item.getProduct().getId());
            }

            Map<Long, Product> productsById = new LinkedHashMap<>();

            for (Long productId : productIds) {
                Product product = getProductForUpdate(productId);
                productsById.put(productId, product);
            }

            for (OrderItem item : order.getItems()) {

                Long productId = item.getProduct().getId();

                Product product = productsById.get(productId);

                int restoredQuantity = Math.addExact(
                        product.getStockQuantity(),
                        item.getQuantity()
                );

                product.setStockQuantity(restoredQuantity);
            }

            for (Product product : productsById.values()) {
                productRepository.save(product);
            }
        }

        order.setStatus(OrderStatus.CANCELLED);

        CustomerOrder updatedOrder = orderRepository.save(order);

        return convertToResponse(updatedOrder);
    }


    // Recupera un ordine bloccando la relativa riga nel database.
    private CustomerOrder getOrderForUpdate(Long id) {

        return orderRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ordine non trovato con ID: " + id
                        )
                );
    }

    // Recupera un prodotto bloccando la relativa riga nel database.
    private Product getProductForUpdate(Long id) {

        return productRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Prodotto non trovato con ID: " + id
                        )
                );
    }
    // Recupera un ordine oppure genera un'eccezione.
    private CustomerOrder getOrderOrThrow(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ordine non trovato con ID: " + id
                        )
                );
    }

    // Recupera un cliente oppure genera un'eccezione.
    private Client getClientOrThrow(Long id) {

        return clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cliente non trovato con ID: " + id
                        )
                );
    }

    // Recupera un prodotto oppure genera un'eccezione.
    private Product getProductOrThrow(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Prodotto non trovato con ID: " + id
                        )
                );
    }

    // Converte un ordine in un DTO di risposta.
    private OrderResponse convertToResponse(CustomerOrder order) {

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            OrderItemResponse itemResponse = new OrderItemResponse(
                    item.getId(),
                    product.getId(),
                    product.getName(),
                    product.getSku(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal()
            );

            itemResponses.add(itemResponse);
        }

        return new OrderResponse(
                order.getId(),
                order.getClient().getId(),
                order.getClient().getName(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                itemResponses
        );
    }

    // Converte una pagina di ordini in una pagina di DTO.
    private Page<OrderResponse> convertPageToResponse(
            Page<CustomerOrder> ordersPage
    ) {

        List<OrderResponse> responses = new ArrayList<>();

        for (CustomerOrder order : ordersPage.getContent()) {

            OrderResponse response = convertToResponse(order);

            responses.add(response);
        }

        return new PageImpl<>(
                responses,
                ordersPage.getPageable(),
                ordersPage.getTotalElements()
        );
    }
}
