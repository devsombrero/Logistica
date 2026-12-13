package br.com.devsombrero.logistica.application.usecase;

import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.application.usecase.entrega.CancelarEntregaUseCase;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Veiculo;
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
class CancelarEntregaUseCaseTest {

    @Mock
    private EntregaPersistenceOutputPort persistence;
    @Mock
    private VeiculoPersistenceOutputPort veiculoPersistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private CancelarEntregaUseCase useCase;

    @Test
    void deveCancelarEntregaAguardandoSemAlterarVeiculo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entregaSalva()));
        when(persistence.atualizar(eq(ID), any())).thenReturn(entrega(StatusEntrega.CANCELADA));

        assertThat(useCase.cancelar(ID).status()).isEqualTo(StatusEntrega.CANCELADA);

        verifyNoInteractions(veiculoPersistence);
        verify(logger).info(CancelarEntregaUseCase.class, "Entrega " + ID + " cancelada com sucesso");
    }

    @Test
    void deveCancelarEntregaEmTransitoELiberarVeiculo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entrega(StatusEntrega.EM_TRANSITO)));
        when(persistence.atualizar(eq(ID), any())).thenReturn(entrega(StatusEntrega.CANCELADA));
        when(veiculoPersistence.buscarPorId(VEICULO_ID))
                .thenReturn(Optional.of(VeiculoFixture.veiculoSalvo().comStatus(StatusVeiculo.EM_USO)));

        useCase.cancelar(ID);

        ArgumentCaptor<Veiculo> captor = ArgumentCaptor.forClass(Veiculo.class);
        verify(veiculoPersistence).atualizar(eq(VEICULO_ID), captor.capture());
        assertThat(captor.getValue().status()).isEqualTo(StatusVeiculo.DISPONIVEL);
    }

    @Test
    void deveCancelarEmTransitoMesmoQuandoVeiculoNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entrega(StatusEntrega.EM_TRANSITO)));
        when(persistence.atualizar(eq(ID), any())).thenReturn(entrega(StatusEntrega.CANCELADA));
        when(veiculoPersistence.buscarPorId(VEICULO_ID)).thenReturn(Optional.empty());

        useCase.cancelar(ID);

        verify(logger).warn(CancelarEntregaUseCase.class, "Veículo " + VEICULO_ID + " não encontrado para liberação");
        verify(veiculoPersistence, never()).atualizar(anyString(), any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void deveExigirId(String id) {
        assertThatThrownBy(() -> useCase.cancelar(id))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID da entrega é obrigatório");
    }

    @Test
    void deveLancarQuandoEntregaNaoEncontrada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.cancelar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Entrega " + ID + " não encontrada");
        verify(logger).warn(CancelarEntregaUseCase.class, "Entrega " + ID + " não encontrada");
    }

    @Test
    void devePropagarRegraDeDominio() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entrega(StatusEntrega.ENTREGUE)));

        assertThatThrownBy(() -> useCase.cancelar(ID)).isInstanceOf(EntidadeUnprocessableException.class);
        verify(persistence, never()).atualizar(anyString(), any());
    }

    @ParameterizedTest
    @EnumSource(value = StatusVeiculo.class, names = {"MANUTENCAO", "INATIVO", "DISPONIVEL"})
    void naoDeveAlterarVeiculoQueNaoEstaEmUso(StatusVeiculo status) {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(entrega(StatusEntrega.EM_TRANSITO)));
        when(persistence.atualizar(eq(ID), any())).thenReturn(entrega(StatusEntrega.EM_TRANSITO));
        when(veiculoPersistence.buscarPorId(VEICULO_ID))
                .thenReturn(Optional.of(VeiculoFixture.veiculoSalvo().comStatus(status)));

        useCase.cancelar(ID);

        verify(veiculoPersistence, never()).atualizar(anyString(), any());
    }
}
