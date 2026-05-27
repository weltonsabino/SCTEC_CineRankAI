package com.cinerankai.infrastructure.documentation;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação OpenAPI/Swagger.
 * Define título, versão e descrição da API exibidos no Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Cria o bean OpenAPI com metadados da aplicação CineRank AI.
     *
     * @return instância configurada de OpenAPI
     */
    @Bean
    public OpenAPI cineRankOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CineRank AI")
                        .version("1.0.0")
                        .description("API REST para cadastro, avaliação e ranking de filmes assistidos.")
                        .contact(new Contact()
                                .name("CineRank AI Team")
                                .url("https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI")));
    }
}
