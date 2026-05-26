# Requirements Document

## Introduction

O domínio `error-handling` implementa o tratamento centralizado de exceções HTTP no CineRank AI. Ele captura exceções lançadas pelos use cases e pelo Bean Validation, e as converte em respostas JSON padronizadas com status HTTP adequado.

Sem este domínio, erros de negócio e validação retornariam respostas inconsistentes ou o formato padrão do Spring Boot (Whitelabel Error Page). Este domínio garante que toda resposta de erro da API siga o mesmo formato JSON, conforme RN12, RN13 e RN14 do `product.md`.

---

## Glossário

| Termo | Definição |
|-------|-----------|
| `@ControllerAdvice` | Anotação Spring que marca uma classe como handler global de exceções para todos os controllers |
| `@ExceptionHandler` | Anotação que mapeia um tipo de exceção para um método handler específico |
| `ErrorResponse` | DTO padronizado de resposta de erro com timestamp, status, error, message e path |
| `MovieNotFoundException` | Exceção lançada quando um filme não é encontrado por ID |
| `DuplicateMovieException` | Exceção lançada quando se tenta cadastrar um filme com título e ano já existentes |
| `MethodArgumentNotValidException` | Exceção do Spring lançada quando a validação Bean Validation falha (`@Valid`) |
| `HttpMessageNotReadableException` | Exceção do Spring lançada quando o body da requisição é inválido ou malformado |
| Timestamp | Data e hora do momento em que o erro ocorreu, no formato ISO 8601 |

---

## Restrições de Implementação

- Este domínio NÃO implementa lógica de negócio
- As exceções de domínio (`MovieNotFoundException`, `DuplicateMovieException`) são definidas em `movie-management` — este domínio apenas as captura
- O `@ControllerAdvice` fica no pacote `api.exception.handler`
- O `ErrorResponse` fica no pacote `api.dto.response`
- Depende do domínio `movie-management` estar completo (as exceções já devem existir)

---

## Requirements

### Requirement 1: Formato Padrão de Resposta de Erro

**User Story:** Como consumidor da API, quero que todos os erros retornem um JSON com estrutura consistente, para que eu possa tratar erros de forma uniforme no frontend.

#### Acceptance Criteria

1. THE `ErrorResponse` SHALL conter os campos: `timestamp` (LocalDateTime), `status` (int), `error` (String), `message` (String), `path` (String)
2. THE campo `timestamp` SHALL ser preenchido com o momento exato em que o erro ocorreu
3. THE campo `status` SHALL ser o código HTTP numérico (ex: `404`, `400`, `409`)
4. THE campo `error` SHALL ser a descrição textual do status HTTP (ex: `"Not Found"`, `"Bad Request"`)
5. THE campo `message` SHALL conter uma mensagem descritiva e legível do erro
6. THE campo `path` SHALL conter o caminho da requisição que gerou o erro (ex: `/movies/42`)
7. THE `Content-Type` da resposta de erro SHALL ser `application/json`

---

### Requirement 2: Tratamento de `MovieNotFoundException`

**User Story:** Como consumidor da API, quero receber `404 Not Found` quando buscar, atualizar ou remover um filme inexistente, para que eu saiba que o recurso não existe.

#### Acceptance Criteria

1. WHEN `MovieNotFoundException` for lançada, THE handler SHALL retornar `404 Not Found`
2. THE `message` SHALL conter o texto da exceção (ex: `"Filme não encontrado com id: 42"`)
3. THE response body SHALL seguir o formato `ErrorResponse`

---

### Requirement 3: Tratamento de `DuplicateMovieException`

**User Story:** Como consumidor da API, quero receber `409 Conflict` quando tentar cadastrar um filme duplicado, para que eu saiba que o filme já existe.

#### Acceptance Criteria

1. WHEN `DuplicateMovieException` for lançada, THE handler SHALL retornar `409 Conflict`
2. THE `message` SHALL conter o texto da exceção (ex: `"Filme já cadastrado com este título e ano"`)
3. THE response body SHALL seguir o formato `ErrorResponse`

---

### Requirement 4: Tratamento de Erros de Validação Bean Validation

**User Story:** Como consumidor da API, quero receber `400 Bad Request` com detalhes dos campos inválidos quando enviar dados incorretos, para que eu possa corrigir a requisição.

#### Acceptance Criteria

1. WHEN `MethodArgumentNotValidException` for lançada, THE handler SHALL retornar `400 Bad Request`
2. THE `message` SHALL conter a lista de erros de validação no formato `"campo: mensagem; campo2: mensagem2"`
3. THE response body SHALL seguir o formato `ErrorResponse`
4. IF múltiplos campos forem inválidos, THEN THE `message` SHALL listar todos os erros separados por `"; "`

---

### Requirement 5: Tratamento de Erros Genéricos

**User Story:** Como consumidor da API, quero receber `500 Internal Server Error` para erros inesperados, para que eu saiba que houve uma falha no servidor.

#### Acceptance Criteria

1. WHEN qualquer exceção não mapeada for lançada, THE handler SHALL retornar `500 Internal Server Error`
2. THE `message` SHALL ser `"Erro interno do servidor. Tente novamente mais tarde."`
3. THE response body SHALL seguir o formato `ErrorResponse`
4. THE handler genérico SHALL capturar `Exception` como fallback
