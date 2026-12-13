package br.com.devsombrero.logistica.application.port.in.entrega;

import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;

public interface IniciarEntregaInputPort {
    RetornoEntrega iniciar(String id);
}
