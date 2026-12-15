package simpleerp.backend.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank(message = "Il nome è obbligatorio")
        @Size(max = 120, message = "Il nome non può superare 120 caratteri")
        String name,

        @Email(message = "Inserire un indirizzo email valido")
        @Size(max = 150)
        String email,

        @Size(max = 30)
        String phone
) {
}
