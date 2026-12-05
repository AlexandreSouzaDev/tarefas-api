package dev.alexandresouza.tarefas.tarefa;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/tarefas")
@Tag(name = "Tarefas", description = "Cadastro e acompanhamento de tarefas")
public class TarefaController {

    private final TarefaService service;

    public TarefaController(TarefaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista tarefas com paginação e filtro opcional por status")
    public PaginaResponse<TarefaResponse> listar(
            @RequestParam(name = "status", required = false) StatusTarefa status,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.listar(status, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma tarefa pelo id")
    public TarefaResponse buscar(@PathVariable("id") Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Cria uma tarefa")
    public ResponseEntity<TarefaResponse> criar(@Valid @RequestBody TarefaRequest request,
                                                UriComponentsBuilder uriBuilder) {
        TarefaResponse criada = service.criar(request);
        URI location = uriBuilder.path("/api/tarefas/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma tarefa")
    public TarefaResponse atualizar(@PathVariable("id") Long id, @Valid @RequestBody TarefaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma tarefa")
    public void excluir(@PathVariable("id") Long id) {
        service.excluir(id);
    }
}
