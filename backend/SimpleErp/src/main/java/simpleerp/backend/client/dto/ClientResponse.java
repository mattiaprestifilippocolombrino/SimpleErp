package simpleerp.backend.client.dto;

public record ClientResponse(
        Long id,
        String name,
        String email,
        String phone
) {
}
