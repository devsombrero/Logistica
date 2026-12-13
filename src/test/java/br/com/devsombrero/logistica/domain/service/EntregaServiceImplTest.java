package br.com.devsombrero.logistica.domain.service;

import br.com.devsombrero.logistica.application.port.in.entrega.*;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import br.com.devsombrero.logistica.support.EntregaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntregaServiceImplTest {

    @Mock
    private BuscarEntregaInputPort buscar;
    @Mock
    private BuscarEntregaPaginadoInputPort buscarPaginado;
    @Mock
    private CadastrarEntregaInputPort cadastrar;
    @Mock
    private AtualizarEntregaInputPort atualizar;
    @Mock
    private IniciarEntregaInputPort iniciar;
    @Mock
    private ConcluirEntregaInputPort concluir;
    @Mock
    private CancelarEntregaInputPort cancelar;

    @InjectMocks
    private EntregaServiceImpl service;

    private final RetornoEntrega retorno = EntregaFixture.retornoEntrega();
    private final Paginado<RetornoEntrega> pagina = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);

    @Test
    void deveDelegarBuscas() {
        when(buscar.buscarPorId(ID)).thenReturn(retorno);
        when(buscar.buscarPorPedido(PEDIDO_ID)).thenReturn(retorno);
        when(buscarPaginado.buscarPaginado(10, 0)).thenReturn(pagina);
        when(buscarPaginado.buscarPorMotorista(MOTORISTA_ID, 10, 0)).thenReturn(pagina);
        when(buscarPaginado.buscarPorStatus(StatusEntrega.AGUARDANDO, 10, 0)).thenReturn(pagina);

        assertThat(service.buscarPorId(ID)).isEqualTo(retorno);
        assertThat(service.buscarPorPedido(PEDIDO_ID)).isEqualTo(retorno);
        assertThat(service.buscarPaginado(10, 0)).isEqualTo(pagina);
        assertThat(service.buscarPorMotorista(MOTORISTA_ID, 10, 0)).isEqualTo(pagina);
        assertThat(service.buscarPorStatus(StatusEntrega.AGUARDANDO, 10, 0)).isEqualTo(pagina);
    }

    @Test
    void deveDelegarOperacoes() {
        Entrega entrega = requisicaoCadastro();
        when(cadastrar.cadastrar(entrega)).thenReturn(retorno);
        when(atualizar.atualizar(ID, entrega)).thenReturn(retorno);
        when(iniciar.iniciar(ID)).thenReturn(retorno);
        when(concluir.concluir(ID)).thenReturn(retorno);
        when(cancelar.cancelar(ID)).thenReturn(retorno);

        assertThat(service.cadastrar(entrega)).isEqualTo(retorno);
        assertThat(service.atualizar(ID, entrega)).isEqualTo(retorno);
        assertThat(service.iniciar(ID)).isEqualTo(retorno);
        assertThat(service.concluir(ID)).isEqualTo(retorno);
        assertThat(service.cancelar(ID)).isEqualTo(retorno);
    }
}
