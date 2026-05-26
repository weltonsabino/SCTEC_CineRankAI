# Design Document

## Overview

O `project-setup` configura a fundação técnica do CineRank AI. Não há lógica de negócio — apenas infraestrutura: Maven, Spring Boot, H2, Swagger, CORS e GitHub Actions. Todas as classes criadas aqui pertencem à camada `infrastructure` ou são configurações transversais.

A arquitetura segue Clean Architecture + Hexagonal: as configurações ficam em `infrastructure.configuration` e `infrastructure.documentation`, isoladas do domínio e dos use cases.

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                  GitHub Actions CI/CD                │
│              (.github/workflows/ci.yml)              │
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│              Spring Boot Application                 │
│           (CineRankAiApplication.java)               │
│                                                      │
│  ┌──────────────────────────────────────────────┐   │
│  │         infrastructure/configuration          │   │
│  │   CorsConfig.java  │  (futuras configs)       │   │
│  ├──────────────────────────────────────────────┤   │
│  │         infrastructure/documentation          │   │
│  │            OpenApiConfig.java                 │   │
│  ├──────────────────────────────────────────────┤   │
│  │              application.yml                  │   │
│  │   H2 · Swagger · JPA · Server Port · CORS    │   │
│  └──────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────┘

Dependências externas:
  pom.xml → Spring Boot 3.x, H2, Springdoc, Lombok, JUnit 5
```

---

## Fluxo de Execução

1. Developer executa `mvn spring-boot:run`
2. Spring Boot carrega `application.yml`
3. H2 Database é inicializado em memória (`jdbc:h2:mem:cinerankai`)
4. `CorsConfig` registra as regras de CORS para `http://localhost:5173`
5. `OpenApiConfig` registra o bean `OpenAPI` com título e versão
6. Springdoc escaneia os controllers e gera o contrato OpenAPI
7. Swagger UI fica disponível em `http://localhost:8080/swagger-ui.html`
8. Aplicação pronta para receber requisições na porta `8080`

---

## Components and Interfaces

### 1. `CineRankAiApplication.java`

```java
package com.cinerankai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação CineRank AI.
 * Ponto de entrada do Spring Boot.
 */
@SpringBootApplication
public class CineRankAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CineRankAiApplication.class, args);
    }
}
```

---

### 2. `infrastructure/configuration/CorsConfig.java`

```java
package com.cinerankai.infrastructure.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração centralizada de CORS.
 * Permite que o frontend React (localhost:5173) consuma a API sem bloqueios.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "Authorization")
                .allowCredentials(false);
    }
}
```

---

### 3. `infrastructure/documentation/OpenApiConfig.java`

```java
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
```

---

## Data Models

Nenhum modelo de domínio é criado neste domínio. As configurações são puramente técnicas.

---

## File Structure

```
projeto-avaliativo-m12-ai-CineRankAI/
├── .github/
│   └── workflows/
│       └── ci.yml                                          ← Pipeline CI/CD
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/cinerankai/
│   │   │       ├── CineRankAiApplication.java              ← Classe principal
│   │   │       ├── api/
│   │   │       │   ├── controller/                         ← (vazio — criado pelos outros domínios)
│   │   │       │   ├── dto/
│   │   │       │   │   ├── request/                        ← (vazio)
│   │   │       │   │   └── response/                       ← (vazio)
│   │   │       │   ├── mapper/                             ← (vazio)
│   │   │       │   └── exception/
│   │   │       │       └── handler/                        ← (vazio — criado por error-handling)
│   │   │       ├── application/
│   │   │       │   ├── usecase/                            ← (vazio)
│   │   │       │   ├── service/                            ← (vazio)
│   │   │       │   └── exception/                          ← (vazio)
│   │   │       ├── domain/
│   │   │       │   ├── model/                              ← (vazio)
│   │   │       │   ├── repository/                         ← (vazio)
│   │   │       │   └── validation/                         ← (vazio)
│   │   │       └── infrastructure/
│   │   │           ├── configuration/
│   │   │           │   └── CorsConfig.java                 ← CORS
│   │   │           ├── documentation/
│   │   │           │   └── OpenApiConfig.java              ← Swagger
│   │   │           └── persistence/
│   │   │               ├── entity/                         ← (vazio)
│   │   │               ├── repository/                     ← (vazio)
│   │   │               └── mapper/                         ← (vazio)
│   │   └── resources/
│   │       └── application.yml                             ← Configuração Spring Boot
│   └── test/
│       └── java/
│           └── com/cinerankai/
│               └── CineRankAiApplicationTests.java         ← Teste de contexto
└── pom.xml                                                 ← Dependências Maven
```

---

## Error Handling

Neste domínio não há tratamento de erros de negócio. Os únicos erros possíveis são de configuração:

| Situação | Comportamento |
|----------|---------------|
| Porta 8080 já em uso | Spring Boot falha ao iniciar com `Address already in use` — resolver manualmente |
| Dependência Maven ausente | Build falha em `mvn compile` com erro de resolução — verificar `pom.xml` |
| H2 não configurado corretamente | Spring Boot falha ao iniciar com erro de datasource — verificar `application.yml` |
| CORS não configurado | Frontend recebe erro `CORS policy` no browser — verificar `CorsConfig.java` |
