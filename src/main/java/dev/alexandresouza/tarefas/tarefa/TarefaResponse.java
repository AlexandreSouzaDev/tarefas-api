package dev.alexandresouza.tarefas.tarefa;

import java.time.Instant;
import java.time.LocalDate;

public record TarefaResponse(
        Long id,
        String titulo,
        String descricao,
        StatusTarefa status,
        Prioridade prioridade,
        LocalDate prazo,
        Instant criadaEm,
        Instant atualizadaEm
) {

    public static TarefaResponse de(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getStatus(),
                tarefa.getPrioridade(),
                tarefa.getPrazo(),
                tarefa.getCriadaEm(),
                tarefa.getAtualizadaEm()
        );
    }
}
