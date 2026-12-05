package dev.alexandresouza.tarefas.tarefa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Testes unitários: o repositório é substituído por um mock do Mockito, sem banco de dados. */
@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository repository;

    @InjectMocks
    private TarefaService service;

    @Test
    @DisplayName("cria a tarefa com status PENDENTE quando o status não é informado")
    void criaTarefaComStatusPendentePorPadrao() {
        when(repository.save(any(Tarefa.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        TarefaResponse criada = service.criar(
                new TarefaRequest("Estudar Spring", "JPA e testes", Prioridade.ALTA, null, null));

        assertThat(criada.titulo()).isEqualTo("Estudar Spring");
        assertThat(criada.prioridade()).isEqualTo(Prioridade.ALTA);
        assertThat(criada.status()).isEqualTo(StatusTarefa.PENDENTE);
        verify(repository).save(any(Tarefa.class));
    }

    @Test
    @DisplayName("lança exceção ao buscar uma tarefa que não existe")
    void lancaExcecaoQuandoTarefaNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L))
                .isInstanceOf(TarefaNaoEncontradaException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("atualiza os campos e o status de uma tarefa existente")
    void atualizaCamposEStatus() {
        Tarefa existente = new Tarefa("Título antigo", null, Prioridade.BAIXA, null);
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        TarefaResponse atualizada = service.atualizar(1L, new TarefaRequest(
                "Título novo", "Com descrição", Prioridade.MEDIA, LocalDate.of(2027, 1, 15), StatusTarefa.CONCLUIDA));

        assertThat(atualizada.id()).isEqualTo(1L);
        assertThat(atualizada.titulo()).isEqualTo("Título novo");
        assertThat(atualizada.prioridade()).isEqualTo(Prioridade.MEDIA);
        assertThat(atualizada.status()).isEqualTo(StatusTarefa.CONCLUIDA);
        assertThat(atualizada.atualizadaEm()).isNotNull();
    }

    @Test
    @DisplayName("não exclui e lança exceção quando a tarefa não existe")
    void naoExcluiTarefaInexistente() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> service.excluir(5L))
                .isInstanceOf(TarefaNaoEncontradaException.class);
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("usa o filtro por status quando ele é informado")
    void filtraPorStatusQuandoInformado() {
        Pageable pageable = PageRequest.of(0, 10);
        Tarefa pendente = new Tarefa("Pendente", null, Prioridade.BAIXA, null);
        when(repository.findByStatus(StatusTarefa.PENDENTE, pageable))
                .thenReturn(new PageImpl<>(List.of(pendente), pageable, 1));

        PaginaResponse<TarefaResponse> pagina = service.listar(StatusTarefa.PENDENTE, pageable);

        assertThat(pagina.itens()).hasSize(1);
        assertThat(pagina.totalItens()).isEqualTo(1);
        verify(repository, never()).findAll(any(Pageable.class));
    }
}
