---
inclusion: always
---

# CineRank AI

Este documento descreve as informações essenciais sobre o produto, seu contexto, objetivos, público-alvo, funcionalidades, regras de negócio, limitações e glossário. Serve como referência permanente para o agente Kiro durante toda geração futura de código, documentação, testes e arquitetura.

---

## Visão Geral

O **CineRank AI** é uma API REST para cadastro, avaliação e ranking de filmes assistidos. A aplicação permite que usuários registrem os filmes que assistiram, atribuam notas, escrevam comentários e consultem rankings e estatísticas gerados automaticamente com base nas avaliações cadastradas.

### Problema

Muitos usuários assistem filmes em diferentes plataformas de streaming e não possuem uma forma simples e centralizada de registrar suas avaliações pessoais, comentários e consultar um ranking dos filmes que mais gostaram.

### Solução

O CineRank AI resolve esse problema oferecendo uma API que permite armazenar filmes avaliados e gerar automaticamente rankings ordenados por nota e estatísticas como média geral, quantidade de filmes por gênero e destaques de melhores e piores avaliações.

---

## Objetivos

- Permitir o cadastro de filmes assistidos com título, gênero, diretor, ano de lançamento e sinopse
- Registrar nota (0 a 10) e comentário da experiência do usuário para cada filme
- Organizar filmes por gênero, diretor e ano de lançamento
- Gerar ranking dos filmes mais bem avaliados, ordenado por nota decrescente
- Gerar estatísticas como média das notas, quantidade de filmes por gênero e destaques
- Demonstrar o uso de IA no ciclo completo de desenvolvimento de software, desde o planejamento até o CI/CD

---

## Público-Alvo

| Perfil | Interesse |
|---|---|
| Cinéfilos e espectadores | Organizar avaliações pessoais de filmes assistidos em diferentes plataformas |
| Estudantes e desenvolvedores | Aprender e estudar uma API REST profissional com Java 21 e Spring Boot |
| Avaliadores acadêmicos | Verificar uso de IA, arquitetura limpa, testes automatizados, documentação e CI/CD |

---

## Funcionalidades Principais

| Funcionalidade | Descrição |
|---|---|
| Cadastrar filme | Registrar um novo filme com título, gênero, diretor, ano e sinopse |
| Listar filmes | Retornar todos os filmes cadastrados com suas avaliações |
| Buscar filme por ID | Consultar os detalhes completos de um filme específico |
| Atualizar avaliação | Alterar nota e/ou comentário de um filme já cadastrado |
| Remover filme | Excluir um filme do sistema, impactando ranking e estatísticas |
| Gerar ranking | Listar filmes ordenados por nota decrescente |
| Gerar estatísticas | Retornar média geral, quantidade por gênero e destaques de avaliações |
| Acessar documentação Swagger | Consultar e testar os endpoints via Swagger UI |
| Executar testes automatizados | Validar regras de negócio e controllers via JUnit 5, Mockito e MockMvc |
| Demonstrar uso de IA | Evidenciar rastreabilidade de prompts e decisões arquiteturais geradas com IA |

---

## Regras de Negócio

| # | Regra |
|---|---|
| RN01 | O título do filme é obrigatório e não pode ser vazio |
| RN02 | O gênero do filme é obrigatório |
| RN03 | O diretor do filme é obrigatório |
| RN04 | O ano de lançamento deve ser um valor numérico válido (ex: entre 1888 e o ano atual) |
| RN05 | A nota deve ser um valor decimal entre 0 e 10 (inclusive) |
| RN06 | O comentário é opcional — pode ser nulo ou vazio |
| RN07 | Não deve existir filme duplicado com o mesmo título e ano de lançamento |
| RN08 | O ranking deve ordenar os filmes por nota de forma decrescente |
| RN09 | As estatísticas devem considerar apenas os filmes efetivamente cadastrados |
| RN10 | A tentativa de buscar, atualizar ou remover um filme inexistente deve retornar erro adequado (`404 Not Found`) |
| RN11 | A remoção de um filme deve impactar imediatamente o ranking e as estatísticas |
| RN12 | Todas as respostas da API devem ser estruturadas em JSON |
| RN13 | Erros de validação devem retornar `400 Bad Request` com mensagem descritiva |
| RN14 | Erros de regra de negócio devem retornar `422 Unprocessable Entity` |

---

## Restrições e Limitações

| Restrição | Detalhe |
|---|---|
| Banco de dados | A aplicação utiliza H2 Database em memória na versão inicial |
| Persistência | Os dados podem ser perdidos ao reiniciar a aplicação, dependendo da configuração do H2 |
| Autenticação | Não haverá autenticação ou autorização nesta versão inicial |
| Integrações externas | Não haverá integração com APIs externas de filmes (ex: TMDB, OMDB) nesta versão |
| Escopo | O foco principal é demonstrar API funcional, frontend simples, arquitetura limpa, testes, documentação, CI/CD e uso de IA |

---

## Diferenciais do Produto

- **Ranking automático**: filmes ordenados por nota sem necessidade de configuração manual
- **Estatísticas de avaliações**: média geral, contagem por gênero e destaques gerados automaticamente
- **Documentação Swagger**: todos os endpoints documentados e testáveis via Swagger UI
- **Arquitetura limpa**: Clean Architecture + Hexagonal Architecture garantem manutenibilidade e testabilidade
- **Projeto guiado por IA**: todas as etapas do desenvolvimento foram apoiadas por IA generativa
- **Rastreabilidade de prompts**: todos os prompts utilizados são registrados em `docs/prompts/` para evidência acadêmica
- **Testes automatizados**: cobertura de regras de negócio e controllers com JUnit 5, Mockito e MockMvc
- **Pipeline CI/CD**: GitHub Actions executa build, lint e testes automaticamente a cada push

---

## Relação com o Projeto Avaliativo

O CineRank AI foi planejado e desenvolvido para demonstrar o uso estruturado de Inteligência Artificial em todas as etapas do ciclo de desenvolvimento de software:

| Etapa | Uso da IA |
|---|---|
| Planejamento | Definição de requisitos, funcionalidades e regras de negócio com apoio de IA |
| Arquitetura | Decisões arquiteturais (Clean Architecture, Hexagonal) geradas e refinadas com IA |
| Geração de código | Controllers, services, use cases, DTOs e mappers gerados com IA |
| Refatoração | Aplicação de Clean Code e SOLID com sugestões da IA |
| Testes | Geração de testes unitários e de controller com IA |
| Documentação | README, Swagger, steerings e documentação técnica produzidos com IA |
| CI/CD | Pipeline GitHub Actions criado com apoio de IA |
| Análise crítica | Revisão e correção de respostas inadequadas geradas pela IA |

---

## Glossário

| Termo | Definição |
|---|---|
| API REST | Interface de programação que segue os princípios REST, utilizando HTTP para comunicação entre sistemas via JSON |
| Filme | Entidade central da aplicação, representando um filme assistido com título, gênero, diretor, ano, nota e comentário |
| Avaliação | Conjunto formado pela nota (0–10) e comentário opcional que o usuário atribui a um filme cadastrado |
| Ranking | Lista ordenada de filmes por nota decrescente, gerada automaticamente pela aplicação |
| Estatística | Conjunto de métricas calculadas sobre as avaliações: média geral, contagem por gênero e destaques |
| Swagger | Ferramenta de documentação interativa que permite visualizar e testar endpoints REST diretamente no navegador |
| OpenAPI | Especificação padrão para descrever APIs REST em formato JSON ou YAML; base do Swagger UI |
| H2 Database | Banco de dados relacional em memória utilizado para desenvolvimento e testes, sem necessidade de instalação externa |
| CI/CD | Continuous Integration / Continuous Delivery — prática de automatizar build, testes e entrega de software via pipeline |
| Prompt | Instrução ou solicitação enviada a uma IA generativa para obter um resultado específico (código, documentação, arquitetura) |
| IA Generativa | Tecnologia de inteligência artificial capaz de gerar texto, código e outros conteúdos a partir de instruções em linguagem natural |
