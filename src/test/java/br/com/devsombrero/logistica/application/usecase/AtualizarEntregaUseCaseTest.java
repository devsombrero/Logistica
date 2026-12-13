package br.com.devsombrero.logistica.application.usecase;

import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.motorista.MotoristaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.application.usecase.entrega.AtualizarEntregaUseCase;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusMotorista;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.support.MotoristaFixture;
import br.com.devsombrero.logistica.support.VeiculoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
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
class AtualizarEntregaUseCaseTest {

    @Mock
    private EntregaPersistenceOutputPort persistence;
    @Mock
    private MotoristaPersistenceOutputPort motoristaPersistence;
    @Mock
    private VeiculoPersistenceOutputPort veiculoPersistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private AtualizarEntregaUseCase useCase;

    @Test
    void deveAtualizarMotoristaVeiculoEObservacao() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));
        when(veiculoPersistence.buscarPorId(VEICULO_ID)).thenReturn(Optional.of(VeiculoFixture.veiculoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenReturn(entregaSalva());

        assertThat(useCase.atualizar(ID, requisicaoAtualizacao(MOTORISTA_ID, VEICULO_ID)).id()).isEqualTo(ID);

        ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
        verify(persistence).atualizar(eq(ID), captor.capture());
        assertThat(captor.getValue().observacao()).isEqualTo(OBSERVACAO);
        verify(logger).info(AtualizarEntregaUseCase.class, "Entrega " + ID + " atualizada com sucesso");
    }

    @Test
    void deveAtualizarSemValidarRecursosNaoInformados() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(persistence.atualizar(eq(ID), any())).thenReturn(entregaSalva());

        useCase.atualizar(ID, requisicaoAtualizacao(null, null));

        verifyNoInteractions(motoristaPersistence, veiculoPersistence);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void deveExigirId(String id) {
        assertThatThrownBy(() -> useCase.atualizar(id, requisicaoAtualizacao(null, null)))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID da entrega é obrigatório");
    }

    @Test
    void deveLancarQuandoEntregaNula() {
        assertThatThrownBy(() -> useCase.atualizar(ID, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("A entrega não pode ser nula");
    }

    @Test
    void deveLancarQuandoNenhumDadoInformado() {
        Entrega vazia = new Entrega(null, null, null, null, null, null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> useCase.atualizar(ID, vazia))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Nenhum dado informado para atualização");
        verifyNoInteractions(persistence);
    }

    @Test
    void deveLancarQuandoEntregaNaoEncontrada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.atualizar(ID, requisicaoAtualizacao(null, null)))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Entrega " + ID + " não encontrada");
        verify(logger).warn(AtualizarEntregaUseCase.class, "Entrega " + ID + " não encontrada");
    }

    @Test
    void deveLancarQuandoMotoristaNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.atualizar(ID, requisicaoAtualizacao(MOTORISTA_ID, null)))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Motorista " + MOTORISTA_ID + " não encontrado");
    }

    @Test
    void deveLancarQuandoMotoristaInativo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID))
                .thenReturn(Optional.of(CadastrarEntregaUseCaseTest.motorista(StatusMotorista.INATIVO)));

        assertThatThrownBy(() -> useCase.atualizar(ID, requisicaoAtualizacao(MOTORISTA_ID, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Motorista " + MOTORISTA_ID + " não está ativo para realizar entregas");
    }

    @Test
    void deveLancarQuandoVeiculoNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(veiculoPersistence.buscarPorId(VEICULO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.atualizar(ID, requisicaoAtualizacao(null, VEICULO_ID)))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Veículo " + VEICULO_ID + " não encontrado");
    }

    @ParameterizedTest
    @EnumSource(value = StatusVeiculo.class, names = {"MANUTENCAO", "INATIVO"})
    void deveLancarQuandoVeiculoIndisponivel(StatusVeiculo status) {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(veiculoPersistence.buscarPorId(VEICULO_ID))
                .thenReturn(Optional.of(VeiculoFixture.veiculoSalvo().comStatus(status)));

        assertThatThrownBy(() -> useCase.atualizar(ID, requisicaoAtualizacao(null, VEICULO_ID)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Veículo " + VEICULO_ID + " não pode ser utilizado no status " + status);
        verify(persistence, never()).atualizar(anyString(), any());
    }

    @Test
    void devePropagarRegraDeDominio() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entrega(StatusEntrega.EM_TRANSITO)));

        assertThatThrownBy(() -> useCase.atualizar(ID, requisicaoAtualizacao(null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        verify(persistence, never()).atualizar(anyString(), any());
    }
}
