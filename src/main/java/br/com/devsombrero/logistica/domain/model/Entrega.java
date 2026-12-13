package br.com.devsombrero.logistica.domain.model;

import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;

import java.time.LocalDateTime;

import static br.com.devsombrero.logistica.utils.PersistenceUtils.valorOuAtual;

public record Entrega(
        String id,
        String pedidoId,
        String motoristaId,
        String veiculoId,
        String enderecoEntrega,
        String cidade,
        String estado,
        LocalDateTime dataSaida,
        LocalDateTime dataEntrega,
        StatusEntrega status,
        String observacao,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {

    public static Entrega criarNova(
            String pedidoId,
            String motoristaId,
            String veiculoId,
            String enderecoEntrega,
            String cidade,
            String estado,
            String observacao
    ) {
        validarObrigatorio(enderecoEntrega, "O endereço de entrega é obrigatório");
        validarObrigatorio(cidade, "A cidade da entrega é obrigatória");
        validarObrigatorio(estado, "O estado da entrega é obrigatório");

        return new Entrega(
                null,
                pedidoId,
                motoristaId,
                veiculoId,
                enderecoEntrega,
                cidade,
                estado,
                null,
                null,
                StatusEntrega.AGUARDANDO,
                observacao,
                null,
                null
        );
    }

    public boolean estaAguardando() {
        return status == StatusEntrega.AGUARDANDO;
    }

    public boolean estaEmTransito() {
        return status == StatusEntrega.EM_TRANSITO;
    }

    public boolean estaCancelada() {
        return status == StatusEntrega.CANCELADA;
    }

    public boolean podeSerCancelada() {
        return estaAguardando() || estaEmTransito();
    }

    public Entrega atualizar(
            String novoMotoristaId,
            String novoVeiculoId,
            String novoEnderecoEntrega,
            String novaCidade,
            String novoEstado,
            String novaObservacao
    ) {
        if (!estaAguardando()) {
            throw new EntidadeUnprocessableException(
                    "Entrega " + id + " não pode ser editada no status " + status);
        }

        return new Entrega(
                id,
                pedidoId,
                valorOuAtual(motoristaId, novoMotoristaId),
                valorOuAtual(veiculoId, novoVeiculoId),
                valorOuAtual(enderecoEntrega, novoEnderecoEntrega),
                valorOuAtual(cidade, novaCidade),
                valorOuAtual(estado, novoEstado),
                dataSaida,
                dataEntrega,
                status,
                novaObservacao != null ? novaObservacao : observacao,
                dataCriacao,
                dataAtualizacao
        );
    }

    public Entrega iniciar() {
        if (!estaAguardando()) {
            throw new EntidadeUnprocessableException(
                    "Entrega " + id + " não pode ser iniciada no status " + status);
        }

        return comStatus(StatusEntrega.EM_TRANSITO, LocalDateTime.now(), dataEntrega);
    }

    public Entrega concluir() {
        if (!estaEmTransito()) {
            throw new EntidadeUnprocessableException(
                    "Entrega " + id + " não pode ser concluída no status " + status);
        }

        return comStatus(StatusEntrega.ENTREGUE, dataSaida, LocalDateTime.now());
    }

    public Entrega cancelar() {
        if (estaCancelada()) {
            throw new EntidadeUnprocessableException("Entrega " + id + " já está cancelada");
        }
        if (!podeSerCancelada()) {
            throw new EntidadeUnprocessableException(
                    "Entrega " + id + " não pode ser cancelada no status " + status);
        }

        return comStatus(StatusEntrega.CANCELADA, dataSaida, dataEntrega);
    }

    private Entrega comStatus(StatusEntrega novoStatus, LocalDateTime novaDataSaida, LocalDateTime novaDataEntrega) {
        return new Entrega(
                id,
                pedidoId,
                motoristaId,
                veiculoId,
                enderecoEntrega,
                cidade,
                estado,
                novaDataSaida,
                novaDataEntrega,
                novoStatus,
                observacao,
                dataCriacao,
                dataAtualizacao
        );
    }

    private static void validarObrigatorio(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new RequisicaoInvalidaException(mensagem);
        }
    }
}
