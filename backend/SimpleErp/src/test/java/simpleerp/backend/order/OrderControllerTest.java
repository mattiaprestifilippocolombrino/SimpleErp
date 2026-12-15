package simpleerp.backend.order;


import simpleerp.backend.exception.GlobalExceptionHandler;
import simpleerp.backend.order.dto.OrderRequest;
import simpleerp.backend.order.dto.OrderResponse;
import simpleerp.backend.order.dto.OrderItemResponse;

import simpleerp.backend.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderControllerTest {

    private OrderService orderService;
    private OrderController orderController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        orderService = mock(OrderService.class);
        orderController = new OrderController(orderService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver()
                )
                .build();
    }

    @Test
    void shouldReturnAllOrders() throws Exception {

        OrderResponse order = createOrderResponse();

        Page<OrderResponse> orderPage = new PageImpl<>(
                List.of(order),
                PageRequest.of(0, 10),
                1
        );

        when(orderService.findAll(any(Pageable.class)))
                .thenReturn(orderPage);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].clientName").value("Mario Rossi"))
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.content[0].totalAmount").value(199.80));

        verify(orderService).findAll(any(Pageable.class));
    }

    @Test
    void shouldReturnOrderById() throws Exception {

        OrderResponse order = createOrderResponse();

        when(orderService.findById(1L))
                .thenReturn(order);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.clientId").value(1))
                .andExpect(jsonPath("$.clientName").value("Mario Rossi"))
                .andExpect(jsonPath("$.items[0].productName").value("Mouse Logitech"));
    }

    @Test
    void shouldReturnOrdersByClient() throws Exception {

        OrderResponse order = createOrderResponse();

        Page<OrderResponse> orderPage = new PageImpl<>(
                List.of(order),
                PageRequest.of(0, 10),
                1
        );

        when(orderService.findByClient(eq(1L), any(Pageable.class)))
                .thenReturn(orderPage);

        mockMvc.perform(get("/api/orders/client/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].clientId").value(1))
                .andExpect(jsonPath("$.content[0].clientName").value("Mario Rossi"));

        verify(orderService).findByClient(eq(1L), any(Pageable.class));
    }

    @Test
    void shouldCreateOrder() throws Exception {

        OrderResponse order = createOrderResponse();

        when(orderService.create(any(OrderRequest.class)))
                .thenReturn(order);

        String requestBody = """
                {
                    "clientId": 1,
                    "items": [
                        {
                            "productId": 1,
                            "quantity": 2
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientName").value("Mario Rossi"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(199.80));

        verify(orderService).create(any(OrderRequest.class));
    }

    @Test
    void shouldRejectNullOrderItem() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientId": 1, "items": [null]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("items[0]")));

        verifyNoInteractions(orderService);
    }

    @Test
    void shouldConfirmOrder() throws Exception {

        OrderResponse order = createOrderResponseWithStatus(
                OrderStatus.CONFIRMED
        );

        when(orderService.confirm(1L))
                .thenReturn(order);

        mockMvc.perform(post("/api/orders/1/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(orderService).confirm(1L);
    }

    @Test
    void shouldCancelOrder() throws Exception {

        OrderResponse order = createOrderResponseWithStatus(
                OrderStatus.CANCELLED
        );

        when(orderService.cancel(1L))
                .thenReturn(order);

        mockMvc.perform(post("/api/orders/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(orderService).cancel(1L);
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {

        when(orderService.findById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Ordine non trovato con ID: 99"
                ));

        mockMvc.perform(get("/api/orders/99"))
                .andExpect(status().isNotFound());
    }

    private OrderResponse createOrderResponse() {

        return createOrderResponseWithStatus(OrderStatus.PENDING);
    }

    private OrderResponse createOrderResponseWithStatus(OrderStatus status) {

        OrderItemResponse item = new OrderItemResponse(
                1L,
                1L,
                "Mouse Logitech",
                "LOG-MX3S",
                2,
                new BigDecimal("99.90"),
                new BigDecimal("199.80")
        );

        return new OrderResponse(
                1L,
                1L,
                "Mario Rossi",
                LocalDateTime.of(2026, 12, 12, 12, 30),
                status,
                new BigDecimal("199.80"),
                List.of(item)
        );
    }
}
