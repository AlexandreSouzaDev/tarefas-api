# Tarefas API

[![CI](https://github.com/AlexandreSouzaDev/tarefas-api/actions/workflows/ci.yml/badge.svg)](https://github.com/AlexandreSouzaDev/tarefas-api/actions/workflows/ci.yml)

API REST de gestão de tarefas feita com **Java 21 e Spring Boot**, com banco **PostgreSQL**, migrações com **Flyway**, autenticação com **Spring Security**, documentação **OpenAPI/Swagger** e testes automatizados com **JUnit 5, Mockito, Testcontainers e REST Assured**. Roda com **Docker Compose** e tem pipeline de **CI no GitHub Actions**.

## Tecnologias

| Camada | Tecnologias |
| --- | --- |
| Linguagem e build | Java 21, Gradle |
| API | Spring Boot 3.5 (Web, Validation, Actuator), APIs RESTful, Problem Details (RFC 7807) |
| Persistência | Spring Data JPA, Hibernate, PostgreSQL 16, Flyway |
| Segurança | Spring Security (HTTP Basic, API stateless) |
| Documentação | springdoc-openapi (OpenAPI 3 + Swagger UI) |
| Testes | JUnit 5, Mockito, AssertJ, Testcontainers, REST Assured |
| Infra | Docker (build multi-stage), Docker Compose, GitHub Actions |

## Endpoints

Todos os endpoints de `/api/tarefas` exigem autenticação (usuário `admin`, senha `admin123` por padrão).

| Método | Rota | O que faz |
| --- | --- | --- |
| GET | `/api/tarefas?status=PENDENTE&page=0&size=10` | Lista tarefas com paginação e filtro opcional por status |
| GET | `/api/tarefas/{id}` | Busca uma tarefa |
| POST | `/api/tarefas` | Cria uma tarefa (201 + cabeçalho `Location`) |
| PUT | `/api/tarefas/{id}` | Atualiza uma tarefa |
| DELETE | `/api/tarefas/{id}` | Exclui uma tarefa (204) |
| GET | `/swagger-ui.html` | Documentação interativa (pública) |
| GET | `/actuator/health` | Saúde da aplicação (pública) |

Exemplo de corpo:

```json
{
  "titulo": "Revisar pull request",
  "descricao": "Conferir testes e documentação",
  "prioridade": "ALTA",
  "prazo": "2027-01-15",
  "status": "EM_ANDAMENTO"
}
```

Status possíveis: `PENDENTE`, `EM_ANDAMENTO`, `CONCLUIDA`. Prioridades: `BAIXA`, `MEDIA`, `ALTA`.

## Como rodar

Só precisa do **Docker Desktop**:

```bash
docker compose up --build
```

Depois abra http://localhost:8080/swagger-ui.html, clique em **Authorize** e entre com `admin` / `admin123`.

## Como rodar os testes

Precisa do **JDK 21** e do **Docker** ligado (os testes de integração sobem um PostgreSQL de verdade num container):

```bash
./gradlew test        # Linux/Mac
.\gradlew.bat test    # Windows
```

- `TarefaServiceTest`: testes unitários da regra de negócio, com o repositório substituído por mocks do Mockito.
- `TarefaApiIntegrationTest`: sobe a aplicação inteira e um PostgreSQL com Testcontainers e testa a API por HTTP com REST Assured (CRUD completo, filtro, validação, autenticação e documentação).

## Estrutura

```
src/main/java/dev/alexandresouza/tarefas
├── config/        SecurityConfig, OpenApiConfig
├── erro/          TratadorDeErros (respostas no padrão Problem Details)
└── tarefa/        Controller → Service → Repository, entidade, DTOs (records)
src/main/resources/db/migration   migrações do Flyway
```

## Decisões

- **DTOs como `record`**: a entidade JPA nunca é exposta direto na API.
- **Flyway controla o esquema** (`ddl-auto: none`): o banco evolui por migrações versionadas, como em produção.
- **Erros no padrão RFC 7807** (`ProblemDetail`): respostas de erro previsíveis, com a lista de campos inválidos.
- **Testes com banco real** (Testcontainers) em vez de H2: o teste roda no mesmo PostgreSQL usado em produção.
