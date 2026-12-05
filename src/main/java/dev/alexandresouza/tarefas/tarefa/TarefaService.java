package dev.alexandresouza.tarefas.tarefa;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TarefaService {

    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<TarefaResponse> listar(StatusTarefa status, Pageable pageable) {
        Page<Tarefa> pagina = (status == null)
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        return PaginaResponse.de(pagina.map(TarefaResponse::de));
    }

    @Transactional(readOnly = true)
    public TarefaResponse buscar(Long id) {
        return TarefaResponse.de(encontrar(id));
    }

    public TarefaResponse criar(TarefaRequest request) {
        Tarefa tarefa = new Tarefa(request.titulo(), request.descricao(), request.prioridade(), request.prazo());
        if (request.status() != null) {
            tarefa.alterarStatus(request.status());
        }
        return TarefaResponse.de(repository.save(tarefa));
    }

    public TarefaResponse atualizar(Long id, TarefaRequest request) {
        Tarefa tarefa = encontrar(id);
        tarefa.atualizar(request.titulo(), request.descricao(), request.prioridade(), request.prazo());
        if (request.status() != null) {
            tarefa.alterarStatus(request.status());
        }
        // A entidade está gerenciada pelo JPA: as mudanças são gravadas no commit da transação.
        return TarefaResponse.de(tarefa);
    }

    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new TarefaNaoEncontradaException(id);
        }
        repository.deleteById(id);
    }

    private Tarefa encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }
}
