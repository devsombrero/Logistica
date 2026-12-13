package br.com.devsombrero.logistica.application.usecase.entrega;

import br.com.devsombrero.logistica.application.port.in.entrega.BuscarEntregaPaginadoInputPort;
import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.motorista.MotoristaPersistenceOutputPort;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarEntregaPaginadoUseCase implements BuscarEntregaPaginadoInputPort {

    private static final int TAMANHO_MAXIMO_PAGINA = 50;

    private final EntregaPersistenceOutputPort entregaPersistenceOutputPort;
    private final MotoristaPersistenceOutputPort motoristaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarEntregaPaginadoUseCase(
            final LoggerOutputPort logger,
            final EntregaPersistenceOutputPort entregaPersistenceOutputPort,
            final MotoristaPersistenceOutputPort motoristaPersistenceOutputPort) {
        this.logger = logger;
        this.entregaPersistenceOutputPort = entregaPersistenceOutputPort;
        this.motoristaPersistenceOutputPort = motoristaPersistenceOutputPort;
    }

    @Override
    public Paginado<RetornoEntrega> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        validarPaginacao(tamanhoPagina, paginaAtual);

        logger.info(getClass(), "Buscando entregas - página " + paginaAtual + ", tamanho " + tamanhoPagina);

        return entregaPersistenceOutputPort
                .buscarPaginado(tamanhoPagina, paginaAtual)
                .map(RetornoEntrega::toResponse);
    }

    @Override
    public Paginado<RetornoEntrega> buscarPorMotorista(String motoristaId, int tamanhoPagina, int paginaAtual) {
        if (motoristaId == null || motoristaId.isBlank()) {
            throw new RequisicaoInvalidaException("O ID do motorista é obrigatório");
        }
        validarPaginacao(tamanhoPagina, paginaAtual);

        if (motoristaPersistenceOutputPort.buscarPorId(motoristaId).isEmpty()) {
            logger.warn(getClass(), "Motorista " + motoristaId + " não encontrado");
            throw new EntidadeNotFoundException("Motorista " + motoristaId + " não encontrado");
        }

        logger.info(getClass(), "Buscando entregas do motorista " + motoristaId);

        return entregaPersistenceOutputPort
                .buscarEntregasPorMotorista(motoristaId, tamanhoPagina, paginaAtual)
                .map(RetornoEntrega::toResponse);
    }

    @Override
    public Paginado<RetornoEntrega> buscarPorStatus(StatusEntrega status, int tamanhoPagina, int paginaAtual) {
        if (status == null) {
            throw new RequisicaoInvalidaException("O status da entrega é obrigatório");
        }
        validarPaginacao(tamanhoPagina, paginaAtual);

        logger.info(getClass(), "Buscando entregas com status " + status);

        return entregaPersistenceOutputPort
                .buscarEntregasPorStatus(status, tamanhoPagina, paginaAtual)
                .map(RetornoEntrega::toResponse);
    }

    private void validarPaginacao(int tamanhoPagina, int paginaAtual) {
        if (paginaAtual < 0) {
            throw new RequisicaoInvalidaException("A página atual não pode ser negativa");
        }
        if (tamanhoPagina < 1 || tamanhoPagina > TAMANHO_MAXIMO_PAGINA) {
            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve estar entre 1 e " + TAMANHO_MAXIMO_PAGINA);
        }
    }
}
