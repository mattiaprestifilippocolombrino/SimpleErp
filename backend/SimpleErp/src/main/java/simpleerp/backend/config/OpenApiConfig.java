package simpleerp.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SimpleERP API",
                version = "1.0",
                description = "API REST per la gestione di clienti, prodotti e ordini."
        )
)
public class OpenApiConfig {
}