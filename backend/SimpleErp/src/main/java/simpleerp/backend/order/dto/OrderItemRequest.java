package simpleerp.backend.order.dto;



import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/*
DTO per la richiesta di ordine di un prodotto, contenente id prodotto e qta.
 */
public record OrderItemRequest(

        @NotNull(message = "L'ID del prodotto è obbligatorio")
        Long productId,

        @NotNull(message = "La quantità è obbligatoria")
        @Min(value = 1, message = "La quantità deve essere almeno 1")
        Integer quantity

) {
}
