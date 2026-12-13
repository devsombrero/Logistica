package br.com.devsombrero.logistica.application.usecase;

import br.com.devsombrero.logistica.application.port.out.cliente.ClientePersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.motorista.MotoristaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.pedido.PedidoPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.application.usecase.entrega.CadastrarEntregaUseCase;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusMotorista;
import br.com.devsombrero.logistica.domain.enumerator.StatusPedido;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Cliente;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Motorista;
import br.com.devsombrero.logistica.support.ClienteFixture;
import br.com.devsombrero.logistica.support.EntregaFixture;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarEntregaUseCaseTest {

    @Mock
    private EntregaPersistenceOutputPort persistence;
    @Mock
    private PedidoPersistenceOutputPort pedidoPersistence;
    @Mock
    private ClientePersistenceOutputPort clientePersistence;
    @Mock
    private MotoristaPersistenceOutputPort motoristaPersistence;
    @Mock
    private VeiculoPersistenceOutputPort veiculoPersistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private CadastrarEntregaUseCase useCase;

    static Motorista motorista(StatusMotorista status) {
        Motorista m = MotoristaFixture.motoristaSalvo();
        return new Motorista(m.id(), m.nome(), m.cpf(), m.telefone(), m.cnh(), m.validadeCnh(),
                status, m.dataCriacao(), m.dataAtualizacao());
    }

    private void pedidoValido() {
        when(pedidoPersistence.buscarPorId(PEDIDO_ID)).thenReturn(Optional.of(PedidoFixture.pedidoSalvo()));
        when(persistence.existePorPedido(PEDIDO_ID)).thenReturn(false);
    }

    private void recursosValidos() {
        pedidoValido();
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));
        when(veiculoPersistence.buscarPorId(VEICULO_ID)).thenReturn(Optional.of(VeiculoFixture.veiculoSalvo()));
    }

    @Test
    void deveCadastrarEntregaAguardando() {
        recursosValidos();
        when(persistence.salvar(any())).thenReturn(entregaSalva());

        RetornoEntrega retorno = useCase.cadastrar(requisicaoCadastro());

        ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
        verify(persistence).salvar(captor.capture());
        assertThat(captor.getValue().status()).isEqualTo(StatusEntrega.AGUARDANDO);
        assertThat(captor.getValue().enderecoEntrega()).isEqualTo(ENDERECO);
        assertThat(retorno.id()).isEqualTo(ID);
        verify(logger).info(CadastrarEntregaUseCase.class, "Entrega " + ID + " cadastrada para o pedido " + PEDIDO_ID);
        verifyNoInteractions(clientePersistence);
    }

    @Test
    void deveUsarEnderecoDoClienteQuandoNaoInformado() {
        recursosValidos();
        Cliente cliente = ClienteFixture.clienteSalvo();
        when(clientePersistence.buscarPorId(PedidoFixture.CLIENTE_ID)).thenReturn(Optional.of(cliente));
        when(persistence.salvar(any())).thenReturn(entregaSalva());

        useCase.cadastrar(new Entrega(null, PEDIDO_ID, MOTORISTA_ID, VEICULO_ID, " ", null, null,
                null, null, null, null, null, null));

        ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
        verify(persistence).salvar(captor.capture());
        assertThat(captor.getValue().enderecoEntrega()).isEqualTo(cliente.endereco());
        assertThat(captor.getValue().cidade()).isEqualTo(cliente.cidade());
        assertThat(captor.getValue().estado()).isEqualTo(cliente.estado());
    }

    @Test
    void deveLancarQuandoClienteDoPedidoNaoEncontrado() {
        recursosValidos();
        when(clientePersistence.buscarPorId(PedidoFixture.CLIENTE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.cadastrar(new Entrega(null, PEDIDO_ID, MOTORISTA_ID, VEICULO_ID,
                null, null, null, null, null, null, null, null, null)))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Cliente " + PedidoFixture.CLIENTE_ID + " não encontrado");
    }

    @Test
    void deveLancarQuandoEntregaNula() {
        assertThatThrownBy(() -> useCase.cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("A entrega não pode ser nula");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void deveExigirPedido(String pedidoId) {
        assertThatThrownBy(() -> useCase.cadastrar(new Entrega(null, pedidoId, MOTORISTA_ID, VEICULO_ID,
                ENDERECO, CIDADE, ESTADO, null, null, null, null, null, null)))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID do pedido é obrigatório");
        verifyNoInteractions(pedidoPersistence);
    }

    @Test
    void deveLancarQuandoPedidoNaoEncontrado() {
        when(pedidoPersistence.buscarPorId(PEDIDO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.cadastrar(requisicaoCadastro()))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Pedido " + PEDIDO_ID + " não encontrado");
        verify(logger).warn(CadastrarEntregaUseCase.class, "Pedido " + PEDIDO_ID + " não encontrado");
    }

    @Test
    void deveLancarQuandoPedidoCancelado() {
        when(pedidoPersistence.buscarPorId(PEDIDO_ID))
                .thenReturn(Optional.of(PedidoFixture.pedido(StatusPedido.CANCELADO)));

        assertThatThrownBy(() -> useCase.cadastrar(requisicaoCadastro()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Pedido " + PEDIDO_ID + " está cancelado e não pode ser entregue");
    }

    @Test
    void deveLancarQuandoPedidoJaPossuiEntrega() {
        when(pedidoPersistence.buscarPorId(PEDIDO_ID)).thenReturn(Optional.of(PedidoFixture.pedidoSalvo()));
        when(persistence.existePorPedido(PEDIDO_ID)).thenReturn(true);

        assertThatThrownBy(() -> useCase.cadastrar(requisicaoCadastro()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe uma entrega para o pedido " + PEDIDO_ID);
        verify(persistence, never()).salvar(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void deveExigirMotorista(String motoristaId) {
        pedidoValido();

        assertThatThrownBy(() -> useCase.cadastrar(new Entrega(null, PEDIDO_ID, motoristaId, VEICULO_ID,
                ENDERECO, CIDADE, ESTADO, null, null, null, null, null, null)))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID do motorista é obrigatório");
    }

    @Test
    void deveLancarQuandoMotoristaNaoEncontrado() {
        pedidoValido();
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.cadastrar(requisicaoCadastro()))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Motorista " + MOTORISTA_ID + " não encontrado");
    }

    @ParameterizedTest
    @EnumSource(value = StatusMotorista.class, names = "ATIVO", mode = EnumSource.Mode.EXCLUDE)
    void deveLancarQuandoMotoristaNaoAtivo(StatusMotorista status) {
        pedidoValido();
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(motorista(status)));

        assertThatThrownBy(() -> useCase.cadastrar(requisicaoCadastro()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Motorista " + MOTORISTA_ID + " não está ativo para realizar entregas");
        verifyNoInteractions(veiculoPersistence);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void deveExigirVeiculo(String veiculoId) {
        pedidoValido();
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));

        assertThatThrownBy(() -> useCase.cadastrar(new Entrega(null, PEDIDO_ID, MOTORISTA_ID, veiculoId,
                ENDERECO, CIDADE, ESTADO, null, null, null, null, null, null)))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O ID do veículo é obrigatório");
    }

    @Test
    void deveLancarQuandoVeiculoNaoEncontrado() {
        pedidoValido();
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));
        when(veiculoPersistence.buscarPorId(VEICULO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.cadastrar(requisicaoCadastro()))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Veículo " + VEICULO_ID + " não encontrado");
    }

    @ParameterizedTest
    @EnumSource(value = StatusVeiculo.class, names = {"MANUTENCAO", "INATIVO"})
    void deveLancarQuandoVeiculoIndisponivel(StatusVeiculo status) {
        pedidoValido();
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));
        when(veiculoPersistence.buscarPorId(VEICULO_ID))
                .thenReturn(Optional.of(VeiculoFixture.veiculoSalvo().comStatus(status)));

        assertThatThrownBy(() -> useCase.cadastrar(requisicaoCadastro()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Veículo " + VEICULO_ID + " não pode ser utilizado no status " + status);
        verify(persistence, never()).salvar(any());
    }

    @Test
    void devePermitirVeiculoEmUso() {
        pedidoValido();
        when(motoristaPersistence.buscarPorId(MOTORISTA_ID)).thenReturn(Optional.of(MotoristaFixture.motoristaSalvo()));
        when(veiculoPersistence.buscarPorId(VEICULO_ID))
                .thenReturn(Optional.of(VeiculoFixture.veiculoSalvo().comStatus(StatusVeiculo.EM_USO)));
        when(persistence.salvar(any())).thenReturn(entregaSalva());

        assertThat(useCase.cadastrar(requisicaoCadastro()).status()).isEqualTo(StatusEntrega.AGUARDANDO);
    }
}
