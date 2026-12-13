package br.com.devsombrero.logistica.application.port.in.entrega;

import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;

public interface ConcluirEntregaInputPort {
    RetornoEntrega concluir(String id);
}
