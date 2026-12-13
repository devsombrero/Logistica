package br.com.devsombrero.logistica.application.usecase;

import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.motorista.MotoristaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.pedido.PedidoPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.application.usecase.entrega.IniciarEntregaUseCase;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusMotorista;
import br.com.devsombrero.logistica.domain.enumerator.StatusPedido;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Veiculo;
import br.com.devsombrero.logistica.support.MotoristaFixture;
import br.com.devsombrero.logistica.support.PedidoFixture;
import br.com.devsombrero.logistica.support.VeiculoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IniciarEntregaUseCaseTest {

    @Mock
    private EntregaPersistenceOutputPort persistence;
    @Mock
    private VeiculoPersistenceOutputPort veiculoPersistence;
    @Mock
    private PedidoPersistenceOutputPort pedidoPersistence;
    @Mock
    private MotoristaPersistenceOutputPort motoristaPersistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private IniciarEntregaUseCase useCase;

    private void entregaPronta() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(pedidoPersistence.buscarPorId(PEDIDO_ID)).thenReturn(Optional.of(PedidoFixture.pedidoSalvo()));
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));
    }

    @Test
    void deveIniciarEntregaEColocarVeiculoEmUso() {
        entregaPronta();
        when(veiculoPersistence.buscarPorId(VEICULO_ID)).thenReturn(Optional.of(VeiculoFixture.veiculoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenReturn(entrega(StatusEntrega.EM_TRANSITO));

        assertThat(useCase.iniciar(ID).status()).isEqualTo(StatusEntrega.EM_TRANSITO);

        ArgumentCaptor<Entrega> entregaCaptor = ArgumentCaptor.forClass(Entrega.class);
        verify(persistence).atualizar(eq(ID), entregaCaptor.capture());
        assertThat(entregaCaptor.getValue().dataSaida()).isNotNull();
        ArgumentCaptor<Veiculo> veiculoCaptor = ArgumentCaptor.forClass(Veiculo.class);
        verify(veiculoPersistence).atualizar(eq(VEICULO_ID), veiculoCaptor.capture());
        assertThat(veiculoCaptor.getValue().status()).isEqualTo(StatusVeiculo.EM_USO);
        verify(logger).info(IniciarEntregaUseCase.class, "Entrega " + ID + " em trânsito");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void deveExigirId(String id) {
        assertThatThrownBy(() -> useCase.iniciar(id))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID da entrega é obrigatório");
    }

    @Test
    void deveLancarQuandoEntregaNaoEncontrada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.iniciar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Entrega " + ID + " não encontrada");
        verify(logger).warn(IniciarEntregaUseCase.class, "Entrega " + ID + " não encontrada");
    }

    @Test
    void devePropagarRegraDeDominioSemConsultarVeiculo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entrega(StatusEntrega.ENTREGUE)));

        assertThatThrownBy(() -> useCase.iniciar(ID)).isInstanceOf(EntidadeUnprocessableException.class);
        verifyNoInteractions(veiculoPersistence);
    }

    @Test
    void deveLancarQuandoVeiculoNaoEncontrado() {
        entregaPronta();
        when(veiculoPersistence.buscarPorId(VEICULO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.iniciar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Veículo " + VEICULO_ID + " não encontrado");
    }

    @ParameterizedTest
    @EnumSource(value = StatusVeiculo.class, names = "DISPONIVEL", mode = EnumSource.Mode.EXCLUDE)
    void deveLancarQuandoVeiculoNaoDisponivel(StatusVeiculo status) {
        entregaPronta();
        when(veiculoPersistence.buscarPorId(VEICULO_ID))
                .thenReturn(Optional.of(VeiculoFixture.veiculoSalvo().comStatus(status)));

        assertThatThrownBy(() -> useCase.iniciar(ID))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Veículo " + VEICULO_ID + " não está disponível para iniciar a entrega");
        verify(persistence, never()).atualizar(anyString(), any());
        verify(veiculoPersistence, never()).atualizar(anyString(), any());
    }

    @Test
    void deveLancarQuandoPedidoNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(pedidoPersistence.buscarPorId(PEDIDO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.iniciar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Pedido " + PEDIDO_ID + " não encontrado");
        verifyNoInteractions(veiculoPersistence);
    }

    @Test
    void deveLancarQuandoPedidoCancelado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(pedidoPersistence.buscarPorId(PEDIDO_ID))
                .thenReturn(Optional.of(PedidoFixture.pedido(StatusPedido.CANCELADO)));

        assertThatThrownBy(() -> useCase.iniciar(ID))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Pedido " + PEDIDO_ID + " está cancelado e não pode ser entregue");
        verifyNoInteractions(veiculoPersistence);
        verify(persistence, never()).atualizar(anyString(), any());
    }

    @Test
    void deveLancarQuandoMotoristaNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(pedidoPersistence.buscarPorId(PEDIDO_ID)).thenReturn(Optional.of(PedidoFixture.pedidoSalvo()));
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.iniciar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Motorista " + MOTORISTA_ID + " não encontrado");
        verifyNoInteractions(veiculoPersistence);
    }

    @ParameterizedTest
    @EnumSource(value = StatusMotorista.class, names = "ATIVO", mode = EnumSource.Mode.EXCLUDE)
    void deveLancarQuandoMotoristaNaoAtivo(StatusMotorista status) {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(pedidoPersistence.buscarPorId(PEDIDO_ID)).thenReturn(Optional.of(PedidoFixture.pedidoSalvo()));
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID))
                .thenReturn(Optional.of(CadastrarEntregaUseCaseTest.motorista(status)));

        assertThatThrownBy(() -> useCase.iniciar(ID))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Motorista " + MOTORISTA_ID + " não está ativo para realizar entregas");
        verifyNoInteractions(veiculoPersistence);
        verify(persistence, never()).atualizar(anyString(), any());
    }
}
