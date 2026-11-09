package br.edu.urnacidada.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
    @Bean public OpenAPI openApi() {
        return new OpenAPI().info(new Info().title("URNA CIDADÃ — API educativa").version("1.0.0")
                .description("Simulação apartidária com candidatos fictícios, sem vínculo com a Justiça Eleitoral."));
    }
}