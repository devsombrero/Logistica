package br.com.devsombrero.logistica.application.usecase.entrega;

import br.com.devsombrero.logistica.application.port.in.entrega.AtualizarEntregaInputPort;
import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.logistica.application.port.out.motorista.MotoristaPersistenceOutputPort;
import br.com.devsombrero.logistica.application.port.out.veiculo.VeiculoPersistenceOutputPort;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusMotorista;
import br.com.devsombrero.logistica.domain.enumerator.StatusVeiculo;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Motorista;
import br.com.devsombrero.logistica.domain.model.Veiculo;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.stream.Stream;

@Component
public class AtualizarEntregaUseCase implements AtualizarEntregaInputPort {

    private final EntregaPersistenceOutputPort entregaPersistenceOutputPort;
    private final MotoristaPersistenceOutputPort motoristaPersistenceOutputPort;
    private final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarEntregaUseCase(
            final LoggerOutputPort logger,
            final EntregaPersistenceOutputPort entregaPersistenceOutputPort,
            final MotoristaPersistenceOutputPort motoristaPersistenceOutputPort,
            final VeiculoPersistenceOutputPort veiculoPersistenceOutputPort) {
        this.logger = logger;
        this.entregaPersistenceOutputPort = entregaPersistenceOutputPort;
        this.motoristaPersistenceOutputPort = motoristaPersistenceOutputPort;
        this.veiculoPersistenceOutputPort = veiculoPersistenceOutputPort;
    }

    @Override
    public RetornoEntrega atualizar(String id, Entrega entrega) {
        validarEntrada(id, entrega);

        logger.info(getClass(), "Iniciando atualização da entrega " + id);

        Entrega entregaAtual = entregaPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Entrega " + id + " não encontrada");
                    return new EntidadeNotFoundException("Entrega " + id + " não encontrada");
                });

        if (entrega.motoristaId() != null) {
            validarMotorista(entrega.motoristaId());
        }
        if (entrega.veiculoId() != null) {
            validarVeiculo(entrega.veiculoId());
        }

        Entrega entregaAtualizada = entregaAtual.atualizar(
                entrega.motoristaId(),
                entrega.veiculoId(),
                entrega.enderecoEntrega(),
                entrega.cidade(),
                entrega.estado(),
                entrega.observacao());

        Entrega salva = entregaPersistenceOutputPort.atualizar(id, entregaAtualizada);

        logger.info(getClass(), "Entrega " + id + " atualizada com sucesso");

        return RetornoEntrega.toResponse(salva);
    }

    private void validarEntrada(String id, Entrega entrega) {
        if (id == null || id.isBlank()) {
            throw new RequisicaoInvalidaException("O ID da entrega é obrigatório");
        }
        if (entrega == null) {
            throw new RequisicaoInvalidaException("A entrega não pode ser nula");
        }

        boolean semAlteracoes = Stream.of(
                entrega.motoristaId(),
                entrega.veiculoId(),
                entrega.enderecoEntrega(),
                entrega.cidade(),
                entrega.estado(),
                entrega.observacao()
        ).allMatch(Objects::isNull);

        if (semAlteracoes) {
            throw new RequisicaoInvalidaException("Nenhum dado informado para atualização");
        }
    }

    private void validarMotorista(String motoristaId) {
        Motorista motorista = motoristaPersistenceOutputPort.buscarPorId(motoristaId)
                .orElseThrow(() -> new EntidadeNotFoundException("Motorista " + motoristaId + " não encontrado"));

        if (motorista.status() != StatusMotorista.ATIVO) {
            throw new EntidadeUnprocessableException(
                    "Motorista " + motoristaId + " não está ativo para realizar entregas");
        }
    }

    private void validarVeiculo(String veiculoId) {
        Veiculo veiculo = veiculoPersistenceOutputPort.buscarPorId(veiculoId)
                .orElseThrow(() -> new EntidadeNotFoundException("Veículo " + veiculoId + " não encontrado"));

        if (veiculo.status() == StatusVeiculo.MANUTENCAO || veiculo.status() == StatusVeiculo.INATIVO) {
            throw new EntidadeUnprocessableException(
                    "Veículo " + veiculoId + " não pode ser utilizado no status " + veiculo.status());
        }
    }
}
