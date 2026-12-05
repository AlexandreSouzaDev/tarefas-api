# Guia de estudo: Tarefas API

Este projeto só conta no currículo se você souber explicar cada parte. Leia este guia com o código aberto, rode o projeto e faça pelo menos dois desafios do final **sozinho**. Na entrevista técnica eles vão pedir para você explicar o que fez.

## 1. Como uma requisição percorre a API

`POST /api/tarefas` passa por estas camadas, nesta ordem:

1. **Spring Security** (`SecurityConfig`): confere o usuário e a senha (HTTP Basic). Sem login, devolve 401.
2. **Controller** (`TarefaController`): recebe o JSON, valida com `@Valid` e chama o service.
3. **Service** (`TarefaService`): aplica a regra de negócio (status padrão PENDENTE, tarefa inexistente gera erro). Tem `@Transactional`.
4. **Repository** (`TarefaRepository`): interface do Spring Data JPA. O Spring gera a implementação sozinho, inclusive o `findByStatus` só pelo nome do método.
5. **Hibernate** transforma a entidade `Tarefa` em `INSERT` no PostgreSQL.

É o mesmo MVC que você usou no Laravel: Controller ≈ Controller, Service ≈ regra que você colocaria num Service/Action, Repository + Entidade ≈ Model do Eloquent.

## 2. Conceitos e onde estão no código

| Conceito | Onde ver | Em uma frase |
| --- | --- | --- |
| Injeção de dependência | construtores do Controller e do Service | O Spring cria os objetos e entrega as dependências pelo construtor. |
| JPA / Hibernate | `Tarefa.java` | `@Entity` mapeia a classe para a tabela `tarefas`; `@Enumerated(STRING)` grava o enum como texto. |
| Spring Data JPA | `TarefaRepository.java` | Herdar `JpaRepository` já dá `save`, `findById`, `findAll` paginado e `deleteById`. |
| Transação e dirty checking | `TarefaService.atualizar` | Dentro do `@Transactional`, mudar a entidade já basta: o Hibernate grava no commit, sem chamar `save`. |
| DTO com `record` | `TarefaRequest`, `TarefaResponse` | A API não expõe a entidade; os records são imutáveis e curtos. |
| Bean Validation | anotações em `TarefaRequest` | `@NotBlank`, `@NotNull`, `@Size` validam a entrada antes de chegar ao service. |
| Tratamento de erros | `TratadorDeErros` | `@RestControllerAdvice` transforma exceções em respostas 404/400 no padrão RFC 7807. |
| Flyway | `db/migration/V1__...sql` | Cada mudança no banco é um arquivo SQL versionado que roda uma vez, em ordem. |
| Spring Security | `SecurityConfig` | API stateless com HTTP Basic; Swagger e health ficam públicos. |
| OpenAPI / Swagger | `OpenApiConfig` + springdoc | Gera a documentação a partir do código, com botão Authorize. |
| Paginação | `listar` no Controller | `Pageable` lê `page`, `size` e `sort` da URL. |

## 3. Testes

- **Teste unitário** (`TarefaServiceTest`): testa só o service. O repositório é um **mock do Mockito** (`@Mock`), configurado com `when(...).thenReturn(...)`. Com `verify(...)` você confere se um método foi ou não chamado. Roda em milissegundos e não precisa de banco.
- **Teste de integração** (`TarefaApiIntegrationTest`): `@SpringBootTest` sobe a aplicação inteira numa porta aleatória. O **Testcontainers** cria um PostgreSQL de verdade num container Docker, e o `@ServiceConnection` liga a aplicação nele sozinho. O **REST Assured** faz requisições HTTP reais e confere status e JSON.
- **Por que não H2?** Banco em memória se comporta diferente do PostgreSQL. Com Testcontainers, o teste roda no mesmo banco da produção.

## 4. Docker e CI

- **Dockerfile multi-stage**: a primeira etapa compila com o JDK; a segunda leva só o JRE e o `.jar`, então a imagem final fica menor. Roda com um usuário sem privilégios.
- **Docker Compose**: sobe o PostgreSQL e a API juntos. O `healthcheck` faz a API esperar o banco ficar pronto.
- **GitHub Actions** (`.github/workflows/ci.yml`): a cada push na `main`, instala o Java 21 e roda `./gradlew build`, que compila e executa todos os testes, inclusive os do Testcontainers.

## 5. Perguntas prováveis na entrevista

1. **Qual a diferença entre `@Controller` e `@RestController`?** O `@RestController` já devolve o retorno como JSON no corpo da resposta (`@ResponseBody` embutido).
2. **Para que serve `@Transactional`?** Para agrupar operações no banco numa transação: ou tudo é gravado, ou nada é. Com `readOnly = true` nas consultas, o Hibernate otimiza a leitura.
3. **Por que DTO em vez de devolver a entidade?** Para não expor detalhes do banco, evitar problemas de lazy loading e poder mudar o banco sem quebrar o contrato da API.
4. **O que é o problema N+1?** Uma consulta traz N registros e depois o ORM faz mais uma consulta para cada um. Resolve com `JOIN FETCH` ou `@EntityGraph`. (Este projeto não tem relacionamentos, mas a pergunta é comum.)
5. **Diferença entre mock e teste de integração?** O mock isola a classe e é rápido; a integração testa as peças juntas, com banco real, e pega erros de configuração e SQL.
6. **Por que Flyway em vez de `ddl-auto: update`?** Porque as mudanças ficam versionadas, revisáveis e se repetem igual em todos os ambientes.
7. **O que é stateless?** O servidor não guarda sessão: cada requisição traz sua própria autenticação.

## 6. Desafios para fazer sozinho

Faça pelo menos dois, com commit seu no GitHub:

1. Adicionar o campo `responsavel` (texto). Precisa de uma migração nova `V2__...sql`, mudar a entidade, os DTOs e um teste.
2. Criar `PATCH /api/tarefas/{id}/status` que muda só o status, com teste de integração.
3. Escrever um teste do controller com `@WebMvcTest` e `@MockitoBean`.
4. Listar só as tarefas atrasadas (`prazo` antes de hoje e status diferente de CONCLUIDA) com um método no repository.
5. **Mensageria:** quando uma tarefa for concluída, publicar um evento no **RabbitMQ** (Spring AMQP) e consumir num listener. Cobre outro requisito da vaga.
6. Migrar para **Spring Boot 4**: o 3.5 recebeu a última versão gratuita em junho de 2026.
