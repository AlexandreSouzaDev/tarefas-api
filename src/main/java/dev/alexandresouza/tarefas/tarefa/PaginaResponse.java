package dev.alexandresouza.tarefas.tarefa;

import org.springframework.data.domain.Page;

import java.util.List;

/** Formato estável de resposta paginada, sem expor a classe Page do Spring diretamente. */
public record PaginaResponse<T>(
        List<T> itens,
        int pagina,
        int tamanho,
        long totalItens,
        int totalPaginas
) {

    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
