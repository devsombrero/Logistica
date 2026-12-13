package br.com.devsombrero.logistica.application.port.in.entrega;

import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;

public interface BuscarEntregaInputPort {
    RetornoEntrega buscarPorId(String id);

    RetornoEntrega buscarPorPedido(String pedidoId);
}
