
package simpleerp.backend.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/*
DTO per un ClientOrder, contiene id cliente e lista di dto OrderItemRequest
 */
public record OrderRequest(

        @NotNull(message = "Il cliente è obbligatorio")
        Long clientId,

        @NotEmpty(message = "L'ordine deve contenere almeno un prodotto")
        List<@NotNull(message = "La riga dell'ordine è obbligatoria") @Valid OrderItemRequest> items

) {
}
