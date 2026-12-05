package dev.alexandresouza.tarefas.tarefa;

public class TarefaNaoEncontradaException extends RuntimeException {

    public TarefaNaoEncontradaException(Long id) {
        super("Tarefa com id " + id + " não encontrada");
    }
}
