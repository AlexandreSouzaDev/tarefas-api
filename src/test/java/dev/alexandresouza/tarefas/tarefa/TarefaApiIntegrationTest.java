package dev.alexandresouza.tarefas.tarefa;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Testes de integração: sobem a aplicação inteira numa porta aleatória e um PostgreSQL real
 * num container Docker (Testcontainers). As requisições HTTP são feitas com REST Assured.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class TarefaApiIntegrationTest {

    private static final String TAREFAS = "/api/tarefas";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @BeforeEach
    void configurarRestAssured() {
        RestAssured.port = port;
        RestAssured.authentication = RestAssured.preemptive().basic("admin", "admin123");
    }

    @Test
    @DisplayName("cria, busca, atualiza e exclui uma tarefa")
    void cicloCompletoDeUmaTarefa() {
        long id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"titulo": "Revisar PR", "descricao": "API de tarefas", "prioridade": "ALTA"}
                        """)
            .when()
                .post(TAREFAS)
            .then()
                .statusCode(201)
                .header("Location", containsString(TAREFAS + "/"))
                .body("titulo", equalTo("Revisar PR"))
                .body("status", equalTo("PENDENTE"))
                .body("criadaEm", notNullValue())
                .extract().jsonPath().getLong("id");

        given()
            .when()
                .get(TAREFAS + "/{id}", id)
            .then()
                .statusCode(200)
                .body("prioridade", equalTo("ALTA"));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"titulo": "Revisar PR", "prioridade": "ALTA", "status": "CONCLUIDA"}
                        """)
            .when()
                .put(TAREFAS + "/{id}", id)
            .then()
                .statusCode(200)
                .body("status", equalTo("CONCLUIDA"));

        given()
            .when()
                .delete(TAREFAS + "/{id}", id)
            .then()
                .statusCode(204);

        given()
            .when()
                .get(TAREFAS + "/{id}", id)
            .then()
                .statusCode(404)
                .body("status", equalTo(404));
    }

    @Test
    @DisplayName("lista apenas as tarefas do status filtrado")
    void filtraPorStatus() {
        criarTarefa("""
                {"titulo": "Escrever testes", "prioridade": "MEDIA"}
                """);
        criarTarefa("""
                {"titulo": "Configurar CI", "prioridade": "ALTA", "status": "EM_ANDAMENTO"}
                """);

        given()
                .queryParam("status", "EM_ANDAMENTO")
            .when()
                .get(TAREFAS)
            .then()
                .statusCode(200)
                .body("itens.titulo", hasItem("Configurar CI"))
                .body("itens.status", everyItem(equalTo("EM_ANDAMENTO")));
    }

    @Test
    @DisplayName("devolve 400 com os campos inválidos")
    void validaCamposObrigatorios() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"titulo": ""}
                        """)
            .when()
                .post(TAREFAS)
            .then()
                .statusCode(400)
                .body("erros.titulo", notNullValue())
                .body("erros.prioridade", notNullValue());
    }

    @Test
    @DisplayName("recusa requisições sem autenticação")
    void recusaSemAutenticacao() {
        given()
                .auth().none()
            .when()
                .get(TAREFAS)
            .then()
                .statusCode(401);
    }

    @Test
    @DisplayName("publica a documentação OpenAPI sem exigir login")
    void documentacaoOpenApiPublica() {
        given()
                .auth().none()
            .when()
                .get("/v3/api-docs")
            .then()
                .statusCode(200)
                .body("info.title", equalTo("Tarefas API"));
    }

    private void criarTarefa(String json) {
        given()
                .contentType(ContentType.JSON)
                .body(json)
            .when()
                .post(TAREFAS)
            .then()
                .statusCode(201);
    }
}
