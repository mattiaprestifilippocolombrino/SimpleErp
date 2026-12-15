package simpleerp.backend.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "Il nome è obbligatorio")
        @Size(max = 120)
        String name,

        @Size(max = 500)
        String description,

        @NotBlank(message = "Il codice SKU è obbligatorio")
        @Size(max = 50)
        String sku,

        @NotNull(message = "Il prezzo è obbligatorio")
        @DecimalMin(value = "0.00", message = "Il prezzo non può essere negativo")
        @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @NotNull(message = "La quantità è obbligatoria")
        @Min(value = 0, message = "La quantità non può essere negativa")
        Integer stockQuantity,

        @NotNull(message = "Lo stato del prodotto è obbligatorio")
        Boolean active

) {
}
