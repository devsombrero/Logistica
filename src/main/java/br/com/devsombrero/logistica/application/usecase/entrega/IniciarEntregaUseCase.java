package br.com.devsombrero.logistica.application.usecase.entrega;

import br.com.devsombrero.logistica.application.port.in.entrega.IniciarEntregaInputPort;
import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Veiculo;
import org.springframework.stereotype.Component;

@Component
public class IniciarEntregaUseCase implements IniciarEntregaInputPort {

    private final EntregaPersistenceOutputPort entregaPersistenceOutputPort;
    private final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public IniciarEntregaUseCase(
            final LoggerOutputPort logger,
            final EntregaPersistenceOutputPort entregaPersistenceOutputPort,
            final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort) {
        this.logger = logger;
        this.entregaPersistenceOutputPort = entregaPersistenceOutputPort;
        this.veiculoPersistenceOutputPort = veiculoPersistenceOutputPort;
    }

    @Override
    public RetornoEntrega iniciar(String id) {
        if (id == null || id.isBlank()) {
            throw new RequisicaoInvalidaException("O ID da entrega é obrigatório");
        }

        logger.info(getClass(), "Iniciando saída da entrega " + id);

        Entrega entregaAtual = entregaPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Entrega " + id + " não encontrada");
                    return new EntidadeNotFoundException("Entrega " + id + " não encontrada");
                });

        Entrega entregaEmTransito = entregaAtual.iniciar();

        Veiculo veiculo = veiculoPersistenceOutputPort.buscarPorId(entregaAtual.veiculoId())
                .orElseThrow(() -> new EntidadeNotFoundException(
                        "Veículo " + entregaAtual.veiculoId() + " não encontrado"));

        if (veiculo.status() != StatusVeiculo.DISPONIVEL) {
            throw new EntidadeUnprocessableException(
                    "Veículo " + veiculo.id() + " não está disponível para iniciar a entrega");
        }

        Entrega salva = entregaPersistenceOutputPort.atualizar(id, entregaEmTransito);
        veiculoPersistenceOutputPort.atualizar(veiculo.id(), veiculo.comStatus(StatusVeiculo.EM_USO));

        logger.info(getClass(), "Entrega " + id + " em trânsito");

        return RetornoEntrega.toResponse(salva);
    }
}
