package br.com.devsombrero.logistica.application.usecase.entrega;

import br.com.devsombrero.logistica.application.port.in.entrega.CancelarEntregaInputPort;
import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import org.springframework.stereotype.Component;

@Component
public class CancelarEntregaUseCase implements CancelarEntregaInputPort {

    private final EntregaPersistenceOutputPort entregaPersistenceOutputPort;
    private final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public CancelarEntregaUseCase(
            final LoggerOutputPort logger,
            final EntregaPersistenceOutputPort entregaPersistenceOutputPort,
            final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort) {
        this.logger = logger;
        this.entregaPersistenceOutputPort = entregaPersistenceOutputPort;
        this.veiculoPersistenceOutputPort = veiculoPersistenceOutputPort;
    }

    @Override
    public RetornoEntrega cancelar(String id) {
        if (id == null || id.isBlank()) {
            throw new RequisicaoInvalidaException("O ID da entrega é obrigatório");
        }

        logger.info(getClass(), "Iniciando cancelamento da entrega " + id);

        Entrega entregaAtual = entregaPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Entrega " + id + " não encontrada");
                    return new EntidadeNotFoundException("Entrega " + id + " não encontrada");
                });

        Entrega salva = entregaPersistenceOutputPort.atualizar(id, entregaAtual.cancelar());

        if (entregaAtual.estaEmTransito()) {
            liberarVeiculo(entregaAtual.veiculoId());
        }

        logger.info(getClass(), "Entrega " + id + " cancelada com sucesso");

        return RetornoEntrega.toResponse(salva);
    }

    private void liberarVeiculo(String veiculoId) {
        veiculoPersistenceOutputPort.buscarPorId(veiculoId).ifPresentOrElse(
                veiculo -> {
                    if (veiculo.status() == StatusVeiculo.EM_USO) {
                        veiculoPersistenceOutputPort.atualizar(
                                veiculo.id(), veiculo.comStatus(StatusVeiculo.DISPONIVEL));
                    }
                },
                () -> logger.warn(getClass(), "Veículo " + veiculoId + " não encontrado para liberação"));
    }
}
