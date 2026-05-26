# Implementation Plan: project-setup

## Overview

Criar a estrutura base do projeto CineRank AI: `pom.xml` com todas as dependências, classe principal Spring Boot, estrutura de pacotes, `application.yml`, configuração de CORS, configuração do Swagger/OpenAPI e pipeline GitHub Actions CI/CD.

---

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1"] },
    { "wave": 2, "tasks": ["2", "3"] },
    { "wave": 3, "tasks": ["4", "5"] },
    { "wave": 4, "tasks": ["6"] }
  ]
}
```

---

## Tasks

### 1. Criar `pom.xml` com dependências Maven

- [ ] Criar `pom.xml` na raiz do projeto com `groupId=com.cinerankai`, `artifactId=cinerankai`, `version=0.0.1-SNAPSHOT`
- [ ] Declarar `java.version=21` e parent `spring-boot-starter-parent 3.x`
- [ ] Adicionar dependências: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`
- [ ] Adicionar dependência H2: `com.h2database:h2` com escopo `runtime`
- [ ] Adicionar dependência Swagger: `org.springdoc:springdoc-openapi-starter-webmvc-ui:2.x`
- [ ] Adicionar dependência Lombok: `org.projectlombok:lombok` com escopo `provided`
- [ ] Adicionar dependência de teste: `spring-boot-starter-test` com escopo `test`
- [ ] Adicionar plugin `spring-boot-maven-plugin`

**Requirements:** 1.1, 1.2, 1.3, 1.4, 1.5, 1.6

---

### 2. Criar classe principal e estrutura de pacotes

- [ ] Criar `src/main/java/com/cinerankai/CineRankAiApplication.java` com `@SpringBootApplication` e método `main`
- [ ] Criar pacotes vazios (com `.gitkeep` ou classe placeholder): `api.controller`, `api.dto.request`, `api.dto.response`, `api.mapper`, `api.exception.handler`
- [ ] Criar pacotes vazios: `application.usecase`, `application.service`, `application.exception`
- [ ] Criar pacotes vazios: `domain.model`, `domain.repository`, `domain.validation`
- [ ] Criar pacotes vazios: `infrastructure.persistence.entity`, `infrastructure.persistence.repository`, `infrastructure.persistence.mapper`
- [ ] Criar pacotes: `infrastructure.configuration`, `infrastructure.documentation`
- [ ] Criar `src/test/java/com/cinerankai/CineRankAiApplicationTests.java` com teste de contexto `@SpringBootTest`

**Requirements:** 6.1, 6.2, 6.3, 6.4

---

### 3. Criar `application.yml`

- [ ] Criar `src/main/resources/application.yml`
- [ ] Configurar datasource H2: `url=jdbc:h2:mem:cinerankai`, `driver-class-name=org.h2.Driver`, `username=sa`, `password=`
- [ ] Configurar JPA: `hibernate.ddl-auto=create-drop`, `show-sql=true`, `database-platform=org.hibernate.dialect.H2Dialect`
- [ ] Habilitar console H2: `spring.h2.console.enabled=true`, `spring.h2.console.path=/h2-console`
- [ ] Configurar porta do servidor: `server.port=8080`
- [ ] Configurar Springdoc: `springdoc.swagger-ui.path=/swagger-ui.html`, `springdoc.api-docs.path=/v3/api-docs`

**Requirements:** 2.1, 2.2, 2.3, 2.4, 2.5, 2.6

---

### 4. Criar configuração de CORS

- [ ] Criar `src/main/java/com/cinerankai/infrastructure/configuration/CorsConfig.java`
- [ ] Implementar `WebMvcConfigurer` e sobrescrever `addCorsMappings`
- [ ] Configurar `allowedOrigins("http://localhost:5173")`
- [ ] Configurar `allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")`
- [ ] Configurar `allowedHeaders("Content-Type", "Authorization")`
- [ ] Anotar a classe com `@Configuration`

**Requirements:** 3.1, 3.2, 3.3, 3.4, 3.5, 3.6

---

### 5. Criar configuração do Swagger/OpenAPI

- [ ] Criar `src/main/java/com/cinerankai/infrastructure/documentation/OpenApiConfig.java`
- [ ] Criar `@Bean` do tipo `OpenAPI` com título `CineRank AI`, versão `1.0.0` e descrição da API
- [ ] Adicionar `Contact` com nome e URL do repositório GitHub
- [ ] Anotar a classe com `@Configuration`

**Requirements:** 4.1, 4.2, 4.3, 4.4, 4.5

---

### 6. Criar pipeline GitHub Actions CI/CD

- [ ] Criar `.github/workflows/ci.yml`
- [ ] Configurar trigger `on: push` para branches `main`, `develop` e `feature/**`
- [ ] Configurar job `build` com `runs-on: ubuntu-latest`
- [ ] Adicionar step `actions/checkout@v4`
- [ ] Adicionar step `actions/setup-java@v4` com `java-version: '21'` e `distribution: 'temurin'`
- [ ] Adicionar step de cache Maven com `actions/cache@v4` apontando para `~/.m2`
- [ ] Adicionar step `mvn clean verify` para compilar e executar testes

**Requirements:** 5.1, 5.2, 5.3, 5.4, 5.5, 5.6
