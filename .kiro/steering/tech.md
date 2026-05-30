---
inclusion: always
---

# Diretrizes Técnicas — CineRank AI

## Objetivo do Documento

Este documento padroniza todas as decisões técnicas do projeto CineRank AI. Serve como referência autoritativa para:

- Padronizar decisões técnicas e convenções de implementação
- Orientar geração automática de código pelo Kiro
- Garantir consistência arquitetural em todo o projeto
- Evitar desvios de padrão entre diferentes partes da aplicação
- Reduzir ambiguidades na interpretação de requisitos técnicos

---

## Padrões REST

### Regras Obrigatórias

- Todos os endpoints seguem o padrão REST
- URLs em **plural** e **kebab-case**
- JSON é o único formato aceito para request e response
- `Content-Type: application/json` obrigatório em todas as requisições com body

### Verbos HTTP

| Verbo | Uso | Exemplo |
|---|---|---|
| `GET` | Consultar recurso(s) | `GET /movies`, `GET /movies/{id}` |
| `POST` | Criar novo recurso | `POST /movies` |
| `PUT` | Atualizar recurso completo | `PUT /movies/{id}` |
| `PATCH` | Atualizar recurso parcialmente | `PATCH /movies/{id}` |
| `DELETE` | Remover recurso | `DELETE /movies/{id}` |

### Status HTTP

| Situação | Status |
|---|---|
| Consulta bem-sucedida | `200 OK` |
| Criação bem-sucedida | `201 Created` |
| Operação sem retorno | `204 No Content` |
| Erro de validação / request inválido | `400 Bad Request` |
| Recurso não encontrado | `404 Not Found` |
| Erro de regra de negócio | `422 Unprocessable Entity` |
| Erro interno do servidor | `500 Internal Server Error` |

### Exemplos de Endpoints

```
GET    /movies              → lista todos os filmes
POST   /movies              → cadastra novo filme
GET    /movies/{id}         → busca filme por ID
PUT    /movies/{id}         → atualiza filme
DELETE /movies/{id}         → remove filme
GET    /movies/ranking      → ranking dos mais bem avaliados
GET    /movies/{id}/reviews → avaliações de um filme
POST   /movies/{id}/reviews → registra avaliação
GET    /movies/statistics   → estatísticas gerais
```

---

## Controllers

### Regras Obrigatórias

- Controllers são **finos** — sem lógica de negócio
- Responsabilidade: receber request, validar entrada, delegar ao use case, retornar response
- Sempre usar `ResponseEntity<T>` para controle explícito do status HTTP
- Usar `@Valid` para acionar Bean Validation automaticamente
- Nunca injetar repositórios diretamente em controllers
- Nunca acessar entidades JPA em controllers

### Estrutura Padrão

```
@RestController
@RequestMapping("/movies")
@Tag(name = "Movies", description = "Gerenciamento de filmes")
public class MovieController {

    private final CreateMovieUseCase createMovieUseCase;

    // construtor com injeção via @RequiredArgsConstructor ou construtor explícito

    @PostMapping
    @Operation(summary = "Cadastrar filme")
    @ApiResponse(responseCode = "201", description = "Filme criado com sucesso")
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody CreateMovieRequest request) {
        MovieResponse response = createMovieUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
```

---

## DTOs

### Regras Obrigatórias

- DTOs separados para **request** e **response** — nunca reutilizar o mesmo DTO
- **Nunca** expor entidades JPA como response
- Validações Bean Validation aplicadas nos DTOs de request
- Nomenclatura consistente e descritiva

### Nomenclatura

| Tipo | Padrão | Exemplo |
|---|---|---|
| Request de criação | `Create{Recurso}Request` | `CreateMovieRequest` |
| Request de atualização | `Update{Recurso}Request` | `UpdateMovieRequest` |
| Response de recurso | `{Recurso}Response` | `MovieResponse` |
| Response de lista | `{Recurso}Response` (lista) | `List<MovieResponse>` |
| Response de ranking | `{Recurso}RankingResponse` | `MovieRankingResponse` |

### Validações Obrigatórias em Requests

```
@NotBlank  → campos de texto obrigatórios
@NotNull   → objetos obrigatórios
@Size      → limites de tamanho
@Positive  → valores numéricos positivos
@Min / @Max → limites numéricos (ex: nota entre 0 e 10)
@Email     → formato de e-mail
```

---

## Use Cases / Services

### Regras Obrigatórias

- Um use case = uma responsabilidade
- Use cases contêm **apenas** regras de negócio e orquestração
- Nunca acessar HTTP, JPA ou infraestrutura diretamente
- Métodos pequenos e focados
- Nomes descritivos que expressam a intenção

### Nomenclatura

| Padrão | Exemplo |
|---|---|
| `Create{Recurso}UseCase` | `CreateMovieUseCase` |
| `Get{Recurso}UseCase` | `GetMovieUseCase` |
| `Update{Recurso}UseCase` | `UpdateMovieUseCase` |
| `Delete{Recurso}UseCase` | `DeleteMovieUseCase` |
| `Get{Recurso}RankingUseCase` | `GetMovieRankingUseCase` |
| `Get{Recurso}StatisticsUseCase` | `GetMovieStatisticsUseCase` |

### Método Principal

Padrão de método: `execute(...)` ou nome descritivo da ação.

---

## Persistência

### Regras Obrigatórias

- **Spring Data JPA** é a abstração oficial de persistência
- Entidades JPA existem **exclusivamente** na camada `infrastructure/persistence/entity`
- Repositórios JPA implementam interfaces definidas no `domain/repository`
- Hibernate é o provedor JPA — não configurar manualmente sem necessidade
- **H2 em memória** para desenvolvimento e testes
- Arquitetura preparada para migração futura para PostgreSQL sem alteração de código

### Restrições

| Regra | Status |
|---|---|
| Entidades JPA fora de `infrastructure` | ❌ Proibido |
| Entidades JPA expostas na API | ❌ Proibido |
| Lógica de negócio em repositórios | ❌ Proibido |
| SQL nativo sem justificativa | ❌ Evitar |
| Repositórios implementando contratos do domínio | ✅ Obrigatório |
| Mappers para conversão entidade ↔ domínio | ✅ Obrigatório |

---

## Mappers

### Regras Obrigatórias

- Mappers são classes dedicadas exclusivamente à conversão entre camadas
- Conversões: `DTO → Domínio`, `Domínio → DTO`, `Domínio → Entidade JPA`, `Entidade JPA → Domínio`
- **Nunca** implementar regra de negócio em mappers
- **Nunca** fazer conversão inline em controllers ou use cases

### Nomenclatura

| Padrão | Exemplo |
|---|---|
| `{Recurso}Mapper` | `MovieMapper` |
| `{Recurso}PersistenceMapper` | `MoviePersistenceMapper` |

---

## Tratamento de Exceções

### Regras Obrigatórias

- `@ControllerAdvice` centraliza **todo** tratamento de exceções HTTP
- Exceções de negócio são lançadas no domínio/application e capturadas no advice
- Response de erro sempre em formato JSON padronizado

### Exceções do Projeto

| Exceção | Status HTTP | Uso |
|---|---|---|
| `MovieNotFoundException` | `404 Not Found` | Filme não encontrado por ID |
| `ReviewNotFoundException` | `404 Not Found` | Avaliação não encontrada |
| `BusinessValidationException` | `422 Unprocessable Entity` | Violação de regra de negócio |
| `DuplicateMovieException` | `409 Conflict` | Filme já cadastrado |

### Formato Padrão de Response de Erro

```json
{
  "timestamp": "2026-05-25T21:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Filme não encontrado com id: 42",
  "path": "/movies/42"
}
```

---

## Validação

### Estratégia

| Tipo | Onde | Ferramenta |
|---|---|---|
| Formato, tamanho, nulidade | DTOs de request | Bean Validation (`@Valid`) |
| Regras de negócio simples | `application` / `domain` | Exceções customizadas |
| Regras complexas de domínio | `domain/model` | Métodos de validação no modelo |

### Anotações Obrigatórias

```
@NotBlank   → título, descrição, campos de texto obrigatórios
@NotNull    → objetos e IDs obrigatórios
@Size       → limites de caracteres
@Positive   → IDs e valores positivos
@Min(0) @Max(10) → notas de avaliação
@Email      → campos de e-mail
```

---

## Lombok

### Uso Permitido

| Anotação | Uso |
|---|---|
| `@Getter` | Gerar getters |
| `@Setter` | Gerar setters (evitar em entidades imutáveis) |
| `@Builder` | Construção fluente de objetos |
| `@RequiredArgsConstructor` | Injeção de dependência via construtor |
| `@AllArgsConstructor` | Quando necessário |
| `@NoArgsConstructor` | Quando necessário (ex: entidades JPA) |
| `@Data` | Apenas em DTOs simples — evitar em entidades |

### Restrições

- Não usar Lombok em interfaces
- Não usar `@Data` em entidades JPA (gera `equals`/`hashCode` problemáticos)
- Priorizar clareza — se Lombok obscurecer o código, escrever explicitamente

---

## Swagger / OpenAPI

### Regras Obrigatórias

- Todos os endpoints documentados com `@Operation`
- Todos os status HTTP possíveis documentados com `@ApiResponse`
- Parâmetros documentados com `@Parameter`
- Recursos agrupados com `@Tag`
- Exemplos de request/response incluídos quando relevante

### URLs Padrão

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| Contrato OpenAPI | `http://localhost:8080/v3/api-docs` |

---

## Testes

### Frameworks

| Framework | Uso |
|---|---|
| JUnit 5 | Framework principal de testes |
| Mockito | Mocks e stubs para isolamento |
| MockMvc | Testes de controllers sem servidor |

### Tipos e Localização

| Tipo | Ferramenta | Localização |
|---|---|---|
| Unitário (use cases, domain) | JUnit 5 + Mockito | `src/test/java/.../application` |
| Controller | MockMvc + `@WebMvcTest` | `src/test/java/.../api/controller` |
| Integração | `@SpringBootTest` + H2 | `src/test/java/.../integration` |

### Regras Obrigatórias

- Toda regra de negócio tem ao menos um teste unitário
- Controllers testados isoladamente com MockMvc
- Padrão **Arrange → Act → Assert** em todos os testes
- Nomes descritivos: `deveLancarExcecaoQuandoNotaForInvalida()`
- Mocks simulam apenas o comportamento necessário para o teste
- Evitar testes acoplados a banco de dados real

---

## Clean Code

- Métodos com responsabilidade única e tamanho reduzido
- Nomes descritivos que expressam intenção — sem abreviações obscuras
- Sem código duplicado — extrair abstrações quando houver repetição
- Sem overengineering — implementar apenas o necessário
- Código legível por outro desenvolvedor sem comentários explicativos
- Comentários apenas para decisões não óbvias de negócio

---

## Convenções de Código

### Nomenclatura de Classes

| Tipo | Padrão | Exemplo |
|---|---|---|
| Controller | `{Recurso}Controller` | `MovieController` |
| Use Case (interface) | `{Acao}{Recurso}UseCase` | `CreateMovieUseCase` |
| Service (implementação) | `{Acao}{Recurso}Service` | `CreateMovieService` |
| Repository (interface) | `{Recurso}Repository` | `MovieRepository` |
| Repository JPA | `{Recurso}JpaRepository` | `MovieJpaRepository` |
| Entidade JPA | `{Recurso}Entity` | `MovieEntity` |
| Modelo de domínio | `{Recurso}` | `Movie` |
| DTO request | `{Acao}{Recurso}Request` | `CreateMovieRequest` |
| DTO response | `{Recurso}Response` | `MovieResponse` |
| Mapper | `{Recurso}Mapper` | `MovieMapper` |
| Exception | `{Descricao}Exception` | `MovieNotFoundException` |

### Nomenclatura de Métodos

| Tipo | Padrão | Exemplo |
|---|---|---|
| Buscar por ID | `findById` | `findById(Long id)` |
| Buscar todos | `findAll` | `findAll()` |
| Criar | `create` / `execute` | `create(request)` |
| Atualizar | `update` | `update(id, request)` |
| Deletar | `delete` | `delete(id)` |
| Verificar existência | `exists` | `existsById(id)` |

### Organização de Pacotes

```
com.cinerankai/
├── api/
│   ├── controller/
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   ├── mapper/
│   └── exception/handler/
├── application/
│   ├── usecase/
│   ├── service/
│   └── exception/
├── domain/
│   ├── model/
│   ├── repository/
│   └── validation/
└── infrastructure/
    ├── persistence/
    │   ├── entity/
    │   ├── repository/
    │   └── mapper/
    ├── configuration/
    └── documentation/
```

---

## Git e Commits

- **Conventional Commits** obrigatório: `feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:`
- Commits pequenos e atômicos — uma mudança por commit
- Branches: `feature/nome-descritivo`, `bugfix/nome-descritivo`
- Nunca commitar diretamente na `main`
- PRs com descrição clara do que foi implementado e como testar

---

## Diretrizes para Geração de Código

Sempre que gerar código para o CineRank AI:

1. Seguir rigorosamente Clean Architecture + Hexagonal
2. Manter separação de responsabilidades — cada classe no pacote correto
3. Gerar código limpo, legível e sem gambiarras
4. Justificar decisões técnicas não óbvias
5. Sugerir melhorias quando identificar oportunidades
6. Evitar duplicação — reutilizar abstrações existentes
7. Não gerar código além do solicitado
8. Verificar consistência com o restante da arquitetura antes de gerar
9. Priorizar manutenibilidade sobre esperteza técnica
10. Manter foco acadêmico e demonstrável para o projeto avaliativo
