package br.com.devsombrero.logistica.application.usecase.entrega;

import br.com.devsombrero.logistica.application.port.in.entrega.BuscarEntregaInputPort;
import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import org.springframework.stereotype.Component;

@Component
public class BuscarEntregaUseCase implements BuscarEntregaInputPort {

    private final EntregaPersistenceOutputPort entregaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarEntregaUseCase(
            final LoggerOutputPort logger,
            final EntregaPersistenceOutputPort entregaPersistenceOutputPort) {
        this.logger = logger;
        this.entregaPersistenceOutputPort = entregaPersistenceOutputPort;
    }

    @Override
    public RetornoEntrega buscarPorId(String id) {
        if (id == null || id.isBlank()) {
            throw new RequisicaoInvalidaException("O ID da entrega é obrigatório");
        }

        logger.info(getClass(), "Buscando entrega " + id);

        return entregaPersistenceOutputPort.buscarPorId(id)
                .map(RetornoEntrega::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Entrega " + id + " não encontrada");
                    return new EntidadeNotFoundException("Entrega " + id + " não encontrada");
                });
    }

    @Override
    public RetornoEntrega buscarPorPedido(String pedidoId) {
        if (pedidoId == null || pedidoId.isBlank()) {
            throw new RequisicaoInvalidaException("O ID do pedido é obrigatório");
        }

        logger.info(getClass(), "Buscando entrega do pedido " + pedidoId);

        return entregaPersistenceOutputPort.buscarPorPedido(pedidoId)
                .map(RetornoEntrega::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Entrega do pedido " + pedidoId + " não encontrada");
                    return new EntidadeNotFoundException("Entrega do pedido " + pedidoId + " não encontrada");
                });
    }
}
