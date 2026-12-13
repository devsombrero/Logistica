package br.com.devsombrero.logistica.application.usecase.entrega;

import br.com.devsombrero.logistica.application.port.in.entrega.CadastrarEntregaInputPort;
import br.com.devsombrero.logistica.application.port.out.cliente.ClientePersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.motorista.MotoristaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.pedido.PedidoPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusMotorista;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Cliente;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Motorista;
import br.com.devsombrero.logistica.domain.model.Pedido;
import br.com.devsombrero.logistica.domain.model.Veiculo;
import org.springframework.stereotype.Component;

@Component
public class CadastrarEntregaUseCase implements CadastrarEntregaInputPort {

    private final EntregaPersistenceOutputPort entregaPersistenceOutputPort;
    private final PedidoPersistenceOutputPort pedidoPersistenceOutputPort;
    private final ClientePersistenceOutputPort clientePersistenceOutputPort;
    private final MotoristaPersistenceOutputPort motoristaPersistenceOutputPort;
    private final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarEntregaUseCase(
            final LoggerOutputPort logger,
            final EntregaPersistenceOutputPort entregaPersistenceOutputPort,
            final PedidoPersistenceOutputPort pedidoPersistenceOutputPort,
            final ClientePersistenceOutputPort clientePersistenceOutputPort,
            final MotoristaPersistenceOutputPort motoristaPersistenceOutputPort,
            final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort) {
        this.logger = logger;
        this.entregaPersistenceOutputPort = entregaPersistenceOutputPort;
        this.pedidoPersistenceOutputPort = pedidoPersistenceOutputPort;
        this.clientePersistenceOutputPort = clientePersistenceOutputPort;
        this.motoristaPersistenceOutputPort = motoristaPersistenceOutputPort;
        this.veiculoPersistenceOutputPort = veiculoPersistenceOutputPort;
    }

    @Override
    public RetornoEntrega cadastrar(Entrega entrega) {
        if (entrega == null) {
            throw new RequisicaoInvalidaException("A entrega não pode ser nula");
        }

        logger.info(getClass(), "Iniciando cadastro de entrega para o pedido " + entrega.pedidoId());

        Pedido pedido = buscarPedido(entrega.pedidoId());

        if (entregaPersistenceOutputPort.existePorPedido(pedido.id())) {
            logger.warn(getClass(), "Pedido " + pedido.id() + " já possui entrega");
            throw new EntidadeUnprocessableException("Já existe uma entrega para o pedido " + pedido.id());
        }

        validarMotorista(entrega.motoristaId());
        validarVeiculo(entrega.veiculoId());

        Entrega novaEntrega = possuiEndereco(entrega)
                ? Entrega.criarNova(
                        pedido.id(),
                        entrega.motoristaId(),
                        entrega.veiculoId(),
                        entrega.enderecoEntrega(),
                        entrega.cidade(),
                        entrega.estado(),
                        entrega.observacao())
                : criarComEnderecoDoCliente(pedido, entrega);

        Entrega salva = entregaPersistenceOutputPort.salvar(novaEntrega);

        logger.info(getClass(), "Entrega " + salva.id() + " cadastrada para o pedido " + pedido.id());

        return RetornoEntrega.toResponse(salva);
    }

    private Pedido buscarPedido(String pedidoId) {
        if (pedidoId == null || pedidoId.isBlank()) {
            throw new RequisicaoInvalidaException("O ID do pedido é obrigatório");
        }

        Pedido pedido = pedidoPersistenceOutputPort.buscarPorId(pedidoId)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Pedido " + pedidoId + " não encontrado");
                    return new EntidadeNotFoundException("Pedido " + pedidoId + " não encontrado");
                });

        if (pedido.estaCancelado()) {
            throw new EntidadeUnprocessableException("Pedido " + pedidoId + " está cancelado e não pode ser entregue");
        }

        return pedido;
    }

    private void validarMotorista(String motoristaId) {
        if (motoristaId == null || motoristaId.isBlank()) {
            throw new RequisicaoInvalidaException("O ID do motorista é obrigatório");
        }

        Motorista motorista = motoristaPersistenceOutputPort.buscarPorId(motoristaId)
                .orElseThrow(() -> new EntidadeNotFoundException("Motorista " + motoristaId + " não encontrado"));

        if (motorista.status() != StatusMotorista.ATIVO) {
            throw new EntidadeUnprocessableException(
                    "Motorista " + motoristaId + " não está ativo para realizar entregas");
        }
    }

    private void validarVeiculo(String veiculoId) {
        if (veiculoId == null || veiculoId.isBlank()) {
            throw new RequisicaoInvalidaException("O ID do veículo é obrigatório");
        }

        Veiculo veiculo = veiculoPersistenceOutputPort.buscarPorId(veiculoId)
                .orElseThrow(() -> new EntidadeNotFoundException("Veículo " + veiculoId + " não encontrado"));

        if (veiculo.status() == StatusVeiculo.MANUTENCAO || veiculo.status() == StatusVeiculo.INATIVO) {
            throw new EntidadeUnprocessableException(
                    "Veículo " + veiculoId + " não pode ser utilizado no status " + veiculo.status());
        }
    }

    private boolean possuiEndereco(Entrega entrega) {
        return entrega.enderecoEntrega() != null && !entrega.enderecoEntrega().isBlank();
    }

    private Entrega criarComEnderecoDoCliente(Pedido pedido, Entrega entrega) {
        Cliente cliente = clientePersistenceOutputPort.buscarPorId(pedido.clienteId())
                .orElseThrow(() -> new EntidadeNotFoundException("Cliente " + pedido.clienteId() + " não encontrado"));

        return Entrega.criarNova(
                pedido.id(),
                entrega.motoristaId(),
                entrega.veiculoId(),
                cliente.endereco(),
                cliente.cidade(),
                cliente.estado(),
                entrega.observacao());
    }
}
