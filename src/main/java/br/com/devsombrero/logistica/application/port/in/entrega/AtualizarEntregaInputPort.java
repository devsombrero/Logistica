package br.com.devsombrero.logistica.application.port.in.entrega;

import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;

public interface AtualizarEntregaInputPort {
    RetornoEntrega atualizar(String id, Entrega entrega);
}
