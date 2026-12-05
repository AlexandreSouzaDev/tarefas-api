package dev.alexandresouza.tarefas.tarefa;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Dados recebidos para criar ou atualizar uma tarefa.
 * O status é opcional: na criação começa como PENDENTE e na atualização mantém o atual.
 */
public record TarefaRequest(
        @Schema(example = "Revisar pull request da API")
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        String titulo,

        @Schema(example = "Conferir testes e documentação")
        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
        String descricao,

        @Schema(example = "ALTA")
        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade,

        @Schema(example = "2027-01-15")
        LocalDate prazo,

        @Schema(example = "PENDENTE")
        StatusTarefa status
) {
}
