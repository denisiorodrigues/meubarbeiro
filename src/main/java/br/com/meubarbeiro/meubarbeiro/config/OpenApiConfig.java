package br.com.meubarbeiro.meubarbeiro.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI meubarbeiroOpenAPI(){
        return new OpenAPI().info(new Info()
                .title("Meu Barbeiro API")
                .version("v1")
                .description("API do sistema Meu Barbeiro")
        );
    }
}
