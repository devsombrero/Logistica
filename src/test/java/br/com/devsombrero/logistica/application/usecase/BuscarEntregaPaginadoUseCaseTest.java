package br.com.devsombrero.logistica.application.usecase;

import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.motorista.MotoristaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.usecase.entrega.BuscarEntregaPaginadoUseCase;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import br.com.devsombrero.logistica.support.MotoristaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarEntregaPaginadoUseCaseTest {

    @Mock
    private EntregaPersistenceOutputPort persistence;
    @Mock
    private MotoristaPersistenceOutputPort motoristaPersistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarEntregaPaginadoUseCase useCase;

    private final Paginado<Entrega> pagina = new Paginado<>(List.of(entregaSalva()), 0, 10, 1, 1L);

    @Test
    void buscarPaginadoDeveConverterResultado() {
        when(persistence.buscarPaginado(10, 0)).thenReturn(pagina);

        Paginado<RetornoEntrega> resultado = useCase.buscarPaginado(10, 0);

        assertThat(resultado.conteudo()).containsExactly(retornoEntrega());
        assertThat(resultado.totalElementos()).isEqualTo(1L);
    }

    @ParameterizedTest
    @CsvSource({"10,-1,A página atual não pode ser negativa",
            "0,0,O tamanho da página deve estar entre 1 e 50",
            "51,0,O tamanho da página deve estar entre 1 e 50"})
    void buscarPaginadoDeveValidarPaginacao(int tamanho, int pagina, String mensagem) {
        assertThatThrownBy(() -> useCase.buscarPaginado(tamanho, pagina))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage(mensagem);
        verifyNoInteractions(persistence);
    }

    @Test
    void buscarPorMotoristaDeveConsultarQuandoMotoristaExiste() {
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));
        when(persistence.buscarEntregasPorMotorista(MOTORISTA_ID, 10, 0)).thenReturn(pagina);

        assertThat(useCase.buscarPorMotorista(MOTORISTA_ID, 10, 0).conteudo()).containsExactly(retornoEntrega());
    }

    @Test
    void buscarPorMotoristaDeveLancarQuandoMotoristaNaoExiste() {
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorMotorista(MOTORISTA_ID, 10, 0))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Motorista " + MOTORISTA_ID + " não encontrado");
        verifyNoInteractions(persistence);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void buscarPorMotoristaDeveExigirId(String motoristaId) {
        assertThatThrownBy(() -> useCase.buscarPorMotorista(motoristaId, 10, 0))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID do motorista é obrigatório");
    }

    @Test
    void buscarPorStatusDeveConsultarPorStatus() {
        when(persistence.buscarEntregasPorStatus(StatusEntrega.AGUARDANDO, 10, 0)).thenReturn(pagina);

        assertThat(useCase.buscarPorStatus(StatusEntrega.AGUARDANDO, 10, 0).conteudo())
                .containsExactly(retornoEntrega());
    }

    @Test
    void buscarPorStatusDeveExigirStatus() {
        assertThatThrownBy(() -> useCase.buscarPorStatus(null, 10, 0))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O status da entrega é obrigatório");
    }
}
