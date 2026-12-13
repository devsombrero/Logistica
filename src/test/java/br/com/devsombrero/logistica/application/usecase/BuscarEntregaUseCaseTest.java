package br.com.devsombrero.logistica.application.usecase;

import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.usecase.entrega.BuscarEntregaUseCase;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarEntregaUseCaseTest {

    @Mock
    private EntregaPersistenceOutputPort persistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarEntregaUseCase useCase;

    @Test
    void buscarPorIdDeveRetornarEntrega() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));

        assertThat(useCase.buscarPorId(ID)).isEqualTo(retornoEntrega());
    }

    @Test
    void buscarPorIdDeveLancarQuandoNaoEncontrada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorId(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Entrega " + ID + " não encontrada");
        verify(logger).warn(BuscarEntregaUseCase.class, "Entrega " + ID + " não encontrada");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void buscarPorIdDeveExigirId(String id) {
        assertThatThrownBy(() -> useCase.buscarPorId(id))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID da entrega é obrigatório");
        verifyNoInteractions(persistence);
    }

    @Test
    void buscarPorPedidoDeveRetornarEntrega() {
        when(persistence.buscarPorPedido(PEDIDO_ID)).thenReturn(Optional.of(entregaSalva()));

        assertThat(useCase.buscarPorPedido(PEDIDO_ID)).isEqualTo(retornoEntrega());
    }

    @Test
    void buscarPorPedidoDeveLancarQuandoNaoEncontrada() {
        when(persistence.buscarPorPedido(PEDIDO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorPedido(PEDIDO_ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Entrega do pedido " + PEDIDO_ID + " não encontrada");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void buscarPorPedidoDeveExigirPedido(String pedidoId) {
        assertThatThrownBy(() -> useCase.buscarPorPedido(pedidoId))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID do pedido é obrigatório");
        verifyNoInteractions(persistence);
    }
}
