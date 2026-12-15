
package simpleerp.backend.order;

import simpleerp.backend.client.Client;
import simpleerp.backend.client.ClientRepository;
import simpleerp.backend.product.Product;
import simpleerp.backend.product.ProductRepository;

import simpleerp.backend.order.dto.OrderRequest;
import simpleerp.backend.order.dto.OrderItemRequest;
import simpleerp.backend.order.dto.OrderResponse;

import simpleerp.backend.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderRepository orderRepository;
    private ClientRepository clientRepository;
    private ProductRepository productRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {

        orderRepository = mock(OrderRepository.class);
        clientRepository = mock(ClientRepository.class);
        productRepository = mock(ProductRepository.class);

        orderService = new OrderService(
                orderRepository,
                clientRepository,
                productRepository
        );
    }

    @Test
    void shouldCreateOrder() {

        Client client = createClient();
        Product product = createProduct();

        when(clientRepository.findById(1L))
                .thenReturn(Optional.of(client));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        // Simuliamo il salvataggio dell'ordine.
        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderRequest request = new OrderRequest(
                1L,
                List.of(new OrderItemRequest(1L, 2))
        );

        OrderResponse response = orderService.create(request);

        assertEquals(OrderStatus.PENDING, response.status());
        assertEquals(new BigDecimal("199.80"), response.totalAmount());
        assertEquals(1, response.items().size());

        // La creazione non deve modificare il magazzino.
        assertEquals(25, product.getStockQuantity());

        verify(clientRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(orderRepository).save(any(CustomerOrder.class));
    }

    @Test
    void shouldRejectDuplicateProductsWhenCreatingOrder() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(createClient()));
        when(productRepository.findById(1L)).thenReturn(Optional.of(createProduct()));
        OrderRequest request = new OrderRequest(
                1L, List.of(new OrderItemRequest(1L, 3), new OrderItemRequest(1L, 3))
        );

        assertThrows(IllegalArgumentException.class, () -> orderService.create(request));
        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldRejectOrderTotalAboveColumnLimit() {
        Product product = createProduct();
        product.setPrice(new BigDecimal("99999999.99"));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(createClient()));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        OrderRequest request = new OrderRequest(1L, List.of(new OrderItemRequest(1L, 101)));

        assertThrows(IllegalArgumentException.class, () -> orderService.create(request));
        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExist() {

        when(orderRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.findById(99L)
        );
    }

    @Test
    void shouldConfirmOrderAndDecreaseStock() {

        Product product = createProduct();
        CustomerOrder order = createOrder(product, 2);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.confirm(1L);

        assertEquals(OrderStatus.CONFIRMED, response.status());

        // 25 disponibili - 2 ordinati = 23.
        assertEquals(23, product.getStockQuantity());

        verify(productRepository).save(product);
        verify(orderRepository).save(order);
    }

    @Test
    void shouldNotConfirmOrderWhenStockIsInsufficient() {

        Product product = createProduct();
        product.setStockQuantity(1);

        CustomerOrder order = createOrder(product, 5);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.confirm(1L)
        );

        // Le scorte non devono essere modificate.
        assertEquals(1, product.getStockQuantity());

        verify(productRepository, never()).save(any(Product.class));
        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    @Test
    void shouldCheckCombinedQuantityForExistingOrderWithDuplicateProducts() {
        Product product = createProduct();
        product.setStockQuantity(5);
        CustomerOrder order = createOrder(product, 3);
        order.addItem(new OrderItem(product, 3, product.getPrice()));
        order.calculateTotal();

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class, () -> orderService.confirm(1L));
        assertEquals(5, product.getStockQuantity());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        verify(productRepository, never()).save(any(Product.class));
        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    @Test
    void shouldCancelConfirmedOrderAndRestoreStock() {

        Product product = createProduct();

        // Simuliamo un prodotto già scaricato dal magazzino.
        product.setStockQuantity(23);

        CustomerOrder order = createOrder(product, 2);
        order.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.cancel(1L);

        assertEquals(OrderStatus.CANCELLED, response.status());

        // 23 disponibili + 2 restituiti = 25.
        assertEquals(25, product.getStockQuantity());

        verify(productRepository).save(product);
        verify(orderRepository).save(order);
    }

    @Test
    void shouldCancelPendingOrderWithoutChangingStock() {

        Product product = createProduct();
        CustomerOrder order = createOrder(product, 2);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.cancel(1L);

        assertEquals(OrderStatus.CANCELLED, response.status());

        // Un ordine PENDING non ha ancora scaricato le scorte.
        assertEquals(25, product.getStockQuantity());

        verify(productRepository, never()).save(any(Product.class));
        verify(orderRepository).save(order);
    }

    @Test
    void shouldNotConfirmAlreadyConfirmedOrder() {

        Product product = createProduct();
        CustomerOrder order = createOrder(product, 2);
        order.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.confirm(1L)
        );

        verifyNoInteractions(productRepository);
        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    @Test
    void shouldNotCancelAlreadyCancelledOrder() {

        CustomerOrder order = createOrder(createProduct(), 2);
        order.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancel(1L)
        );

        verifyNoInteractions(productRepository);
        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    @Test
    void shouldNotCancelShippedOrder() {

        CustomerOrder order = createOrder(createProduct(), 2);
        order.setStatus(OrderStatus.SHIPPED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancel(1L)
        );

        verifyNoInteractions(productRepository);
        verify(orderRepository, never()).save(any(CustomerOrder.class));
    }

    private Client createClient() {

        return new Client(
                "Mario Rossi",
                "mario@example.com",
                "3331234567"
        );
    }

    private Product createProduct() {

        return new Product(
                1L,
                "Mouse Logitech",
                "Mouse wireless",
                "LOG-MX3S",
                new BigDecimal("99.90"),
                25,
                true
        );
    }

    private CustomerOrder createOrder(Product product, int quantity) {

        CustomerOrder order = new CustomerOrder();

        order.setClient(createClient());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        OrderItem item = new OrderItem(
                product,
                quantity,
                product.getPrice()
        );

        order.addItem(item);
        order.calculateTotal();

        return order;
    }
}
