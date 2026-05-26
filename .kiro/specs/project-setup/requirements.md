# Requirements Document

## Introduction

O domínio `project-setup` cobre a estrutura base do projeto CineRank AI. Ele é responsável por configurar o projeto Maven, o pacote raiz Java, as dependências do Spring Boot, o banco de dados H2, o Swagger/OpenAPI, o CORS para o frontend e o pipeline de CI/CD com GitHub Actions.

Este domínio não entrega funcionalidade de negócio — ele cria a fundação sobre a qual todos os outros domínios serão construídos. Sem ele, nenhum outro domínio pode ser implementado.

---

## Glossário

| Termo | Definição |
|-------|-----------|
| `pom.xml` | Arquivo de configuração do Maven que declara dependências, plugins e metadados do projeto |
| Spring Boot | Framework Java que simplifica a criação de aplicações standalone com configuração automática |
| H2 Database | Banco de dados relacional em memória usado para desenvolvimento e testes, sem instalação externa |
| Swagger UI | Interface web gerada automaticamente para visualizar e testar endpoints REST |
| OpenAPI | Especificação padrão para descrever APIs REST; base do Swagger UI |
| CORS | Cross-Origin Resource Sharing — mecanismo HTTP que permite requisições entre origens diferentes |
| GitHub Actions | Plataforma de CI/CD integrada ao GitHub para automatizar build, testes e validações |
| `application.yml` | Arquivo de configuração do Spring Boot em formato YAML |
| Pacote base | Namespace raiz do projeto Java: `com.cinerankai` |
| Bean Validation | Especificação Java para validação declarativa de campos via anotações (`@NotBlank`, `@Min`, etc.) |
| Springdoc OpenAPI | Biblioteca que gera automaticamente a documentação Swagger a partir das anotações do Spring |

---

## Restrições de Implementação

- Este domínio NÃO implementa nenhuma regra de negócio
- Este domínio NÃO cria controllers, services, use cases ou entidades de domínio
- O banco de dados configurado é exclusivamente H2 em memória — sem PostgreSQL nesta fase
- Não há autenticação ou segurança nesta versão
- O frontend não é configurado neste domínio (coberto por `frontend-web`)
- Todos os outros domínios dependem deste domínio estar completo

---

## Requirements

### Requirement 1: Estrutura Maven e Dependências

**User Story:** Como desenvolvedor, quero um `pom.xml` configurado com todas as dependências necessárias, para que o projeto compile e execute sem configuração manual adicional.

#### Acceptance Criteria

1. THE `pom.xml` SHALL declare `java.version` como `21` e `spring-boot.version` compatível com `3.x`
2. THE `pom.xml` SHALL incluir as dependências: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `h2`, `springdoc-openapi-starter-webmvc-ui`, `lombok`
3. THE `pom.xml` SHALL incluir as dependências de teste: `spring-boot-starter-test` com escopo `test`
4. THE `pom.xml` SHALL declarar o `groupId` como `com.cinerankai`, `artifactId` como `cinerankai` e `version` como `0.0.1-SNAPSHOT`
5. WHEN o comando `mvn clean compile` for executado, THE build SHALL completar sem erros
6. WHEN o comando `mvn test` for executado, THE build SHALL executar os testes sem falhas de configuração

---

### Requirement 2: Configuração da Aplicação Spring Boot

**User Story:** Como desenvolvedor, quero um arquivo `application.yml` configurado corretamente, para que a aplicação inicie com H2, Swagger e CORS habilitados sem configuração adicional.

#### Acceptance Criteria

1. THE `application.yml` SHALL configurar o H2 com `spring.datasource.url=jdbc:h2:mem:cinerankai`, `driver-class-name=org.h2.Driver` e `spring.jpa.hibernate.ddl-auto=create-drop`
2. THE `application.yml` SHALL habilitar o console H2 em `http://localhost:8080/h2-console` com `spring.h2.console.enabled=true`
3. THE `application.yml` SHALL configurar `spring.jpa.show-sql=true` para ambiente de desenvolvimento
4. THE `application.yml` SHALL definir `server.port=8080`
5. WHEN a aplicação iniciar, THE Swagger UI SHALL estar acessível em `http://localhost:8080/swagger-ui.html`
6. WHEN a aplicação iniciar, THE contrato OpenAPI SHALL estar disponível em `http://localhost:8080/v3/api-docs`

---

### Requirement 3: Configuração de CORS

**User Story:** Como desenvolvedor frontend, quero que o backend aceite requisições de `http://localhost:5173`, para que o frontend React possa consumir a API sem erros de CORS durante o desenvolvimento.

#### Acceptance Criteria

1. THE configuração de CORS SHALL permitir requisições originadas de `http://localhost:5173`
2. THE configuração de CORS SHALL permitir os métodos HTTP: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`
3. THE configuração de CORS SHALL permitir o header `Content-Type: application/json`
4. THE configuração de CORS SHALL ser implementada via `WebMvcConfigurer` no pacote `infrastructure.configuration`
5. IF uma requisição OPTIONS (preflight) for recebida de `http://localhost:5173`, THEN THE servidor SHALL responder com status `200 OK` e os headers CORS corretos
6. THE configuração de CORS NÃO SHALL usar `@CrossOrigin` diretamente nos controllers — a configuração deve ser centralizada

---

### Requirement 4: Configuração do Swagger/OpenAPI

**User Story:** Como desenvolvedor, quero que a documentação Swagger seja gerada automaticamente com título, descrição e versão do projeto, para que a API seja autodocumentada e testável via browser.

#### Acceptance Criteria

1. THE configuração OpenAPI SHALL definir o título da API como `CineRank AI`
2. THE configuração OpenAPI SHALL definir a versão como `1.0.0` e incluir uma descrição do sistema
3. THE configuração OpenAPI SHALL ser implementada como um `@Bean` do tipo `OpenAPI` no pacote `infrastructure.documentation`
4. WHEN o Swagger UI for acessado, THE interface SHALL exibir todos os endpoints agrupados por `@Tag`
5. THE configuração OpenAPI SHALL incluir informações de contato do projeto

---

### Requirement 5: Pipeline CI/CD com GitHub Actions

**User Story:** Como desenvolvedor, quero um pipeline GitHub Actions que execute build e testes automaticamente a cada push, para que erros de compilação e falhas de teste sejam detectados antes do merge.

#### Acceptance Criteria

1. THE pipeline SHALL ser acionado em pushes para as branches `main`, `develop` e `feature/**`
2. THE pipeline SHALL executar `mvn clean verify` para compilar e testar o projeto
3. THE pipeline SHALL usar Java 21 via `actions/setup-java`
4. THE pipeline SHALL usar cache do Maven para acelerar builds subsequentes
5. WHEN o build falhar, THE pipeline SHALL marcar o check como falho e impedir o merge via branch protection
6. THE arquivo de workflow SHALL estar em `.github/workflows/ci.yml`

---

### Requirement 6: Classe Principal e Estrutura de Pacotes

**User Story:** Como desenvolvedor, quero a classe principal Spring Boot e a estrutura de pacotes criada, para que o projeto tenha uma base organizada seguindo Clean Architecture desde o início.

#### Acceptance Criteria

1. THE classe principal SHALL ser `CineRankAiApplication` no pacote `com.cinerankai` com a anotação `@SpringBootApplication`
2. THE estrutura de pacotes SHALL incluir: `api.controller`, `api.dto.request`, `api.dto.response`, `api.mapper`, `api.exception.handler`, `application.usecase`, `application.service`, `application.exception`, `domain.model`, `domain.repository`, `domain.validation`, `infrastructure.persistence.entity`, `infrastructure.persistence.repository`, `infrastructure.persistence.mapper`, `infrastructure.configuration`, `infrastructure.documentation`
3. WHEN a aplicação for iniciada com `mvn spring-boot:run`, THE servidor SHALL subir na porta `8080` sem erros
4. THE pacote base SHALL ser `com.cinerankai` em todos os arquivos Java do projeto
