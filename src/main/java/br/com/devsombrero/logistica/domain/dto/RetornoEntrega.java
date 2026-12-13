package br.com.devsombrero.logistica.domain.dto;

import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;

import java.time.LocalDateTime;

public record RetornoEntrega(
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
        String observacao
) {
    public static RetornoEntrega toResponse(Entrega entrega) {
        return new RetornoEntrega(
                entrega.id(),
                entrega.pedidoId(),
                entrega.motoristaId(),
                entrega.veiculoId(),
                entrega.enderecoEntrega(),
                entrega.cidade(),
                entrega.estado(),
                entrega.dataSaida(),
                entrega.dataEntrega(),
                entrega.status(),
                entrega.observacao()
        );
    }
}
