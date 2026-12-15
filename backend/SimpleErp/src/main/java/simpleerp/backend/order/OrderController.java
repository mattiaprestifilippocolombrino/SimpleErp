package simpleerp.backend.order;



import simpleerp.backend.order.dto.OrderRequest;
import simpleerp.backend.order.dto.OrderResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/*
Controller rest che espone gli endpoint per la gestione degli ordini
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "API per la gestione degli ordini")
public class OrderController {

    private final OrderService orderService;

    // Dependency Injection tramite costruttore
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Recupera tutti gli ordini
    @GetMapping
    @Operation(summary = "Recupera tutti gli ordini")
    public Page<OrderResponse> getOrders(
            @PageableDefault(
                    size = 10,
                    sort = "orderDate",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return orderService.findAll(pageable);
    }

    // Recupera un ordine tramite ID
    @GetMapping("/{id}")
    @Operation(summary = "Recupera un ordine tramite ID")
    public OrderResponse getOrderById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    // Recupera gli ordini di un cliente
    @GetMapping("/client/{clientId}")
    @Operation(summary = "Recupera gli ordini di un cliente")
    public Page<OrderResponse> getOrdersByClient(
            @PathVariable Long clientId,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return orderService.findByClient(clientId, pageable);
    }

    // Crea un nuovo ordine
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un nuovo ordine")
    public OrderResponse createOrder(
            @Valid @RequestBody OrderRequest request
    ) {
        return orderService.create(request);
    }

    // Conferma un ordine
    @PostMapping("/{id}/confirm")
    @Operation(summary = "Conferma un ordine")
    public OrderResponse confirmOrder(@PathVariable Long id) {
        return orderService.confirm(id);
    }

    // Annulla un ordine
    @PostMapping("/{id}/cancel")
    @Operation(summary = "Annulla un ordine")
    public OrderResponse cancelOrder(@PathVariable Long id) {
        return orderService.cancel(id);
    }
}
