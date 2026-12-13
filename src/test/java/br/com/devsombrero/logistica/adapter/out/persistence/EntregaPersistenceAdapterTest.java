package br.com.devsombrero.logistica.adapter.out.persistence;

import br.com.devsombrero.logistica.adapter.out.persistence.entrega.EntregaDocument;
import br.com.devsombrero.logistica.adapter.out.persistence.entrega.EntregaMongoRepository;
import br.com.devsombrero.logistica.adapter.out.persistence.entrega.EntregaPersistenceAdapter;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntregaPersistenceAdapterTest {

    private static final Sort ORDENACAO = Sort.by(Sort.Direction.DESC, "dataCriacao");

    @Mock
    private EntregaMongoRepository repository;

    @InjectMocks
    private EntregaPersistenceAdapter adapter;

    private final Entrega entrega = entregaSalva();
    private final EntregaDocument document = EntregaDocument.fromDomain(entrega);

    @Test
    void buscarPaginadoDeveConsultarComOrdenacaoEConverter() {
        Pageable pageable = PageRequest.of(1, 2, ORDENACAO);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Entrega> resultado = adapter.buscarPaginado(2, 1);

        assertThat(resultado.conteudo()).containsExactly(entrega);
        assertThat(resultado.totalPaginas()).isEqualTo(2);
        assertThat(resultado.totalElementos()).isEqualTo(3L);
    }

    @Test
    void buscarPaginadoDeveUsarPadroesQuandoParametrosInvalidos() {
        Pageable pageable = PageRequest.of(0, 20, ORDENACAO);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        assertThat(adapter.buscarPaginado(0, -1).tamanhoPagina()).isEqualTo(20);
    }

    @Test
    void buscarPorMotoristaEStatusDevemConsultarRepositorio() {
        Pageable pageable = PageRequest.of(0, 10, ORDENACAO);
        when(repository.findByMotoristaId(MOTORISTA_ID, pageable))
                .thenReturn(new PageImpl<>(List.of(document), pageable, 1));
        when(repository.findByStatus(StatusEntrega.AGUARDANDO, pageable))
                .thenReturn(new PageImpl<>(List.of(document), pageable, 1));

        assertThat(adapter.buscarEntregasPorMotorista(MOTORISTA_ID, 10, 0).conteudo()).containsExactly(entrega);
        assertThat(adapter.buscarEntregasPorStatus(StatusEntrega.AGUARDANDO, 10, 0).conteudo()).containsExactly(entrega);
    }

    @Test
    void buscarPorPedidoEExistenciaDevemConsultarRepositorio() {
        when(repository.findByPedidoId(PEDIDO_ID)).thenReturn(Optional.of(document));
        when(repository.existsByPedidoId(PEDIDO_ID)).thenReturn(true);

        assertThat(adapter.buscarPorPedido(PEDIDO_ID)).contains(entrega);
        assertThat(adapter.existePorPedido(PEDIDO_ID)).isTrue();
    }

    @Test
    void buscarPorIdDeveConverterDocumento() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter.buscarPorId(ID)).contains(entrega);
    }

    @Test
    void salvarDevePersistirDocumento() {
        when(repository.save(document)).thenReturn(document);

        assertThat(adapter.salvar(entrega)).isEqualTo(entrega);
    }

    @Test
    void atualizarDeveMesclarEPersistir() {
        Entrega emTransito = entrega(StatusEntrega.EM_TRANSITO);
        EntregaDocument esperado = document.atualizar(emTransito);
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.save(esperado)).thenReturn(esperado);

        assertThat(adapter.atualizar(ID, emTransito).status()).isEqualTo(StatusEntrega.EM_TRANSITO);
    }

    @Test
    void atualizarDeveLancarQuandoNaoEncontrada() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.atualizar(ID, entrega))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Entrega " + ID + " não encontrada");
        verify(repository, never()).save(any());
    }

    @Test
    void deletarDeveRemoverQuandoExiste() {
        when(repository.existsById(ID)).thenReturn(true);

        adapter.deletar(ID);

        verify(repository).deleteById(ID);
    }

    @Test
    void deletarDeveLancarQuandoNaoExiste() {
        when(repository.existsById(ID)).thenReturn(false);

        assertThatThrownBy(() -> adapter.deletar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Entrega " + ID + " não encontrada");
        verify(repository, never()).deleteById(anyString());
    }
}
