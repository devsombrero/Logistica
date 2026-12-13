package br.com.devsombrero.logistica.application.port.out.entrega;

import br.com.devsombrero.logistica.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;

import java.util.Optional;

public interface EntregaPersistenceOutputPort extends CrudPersistenceOutputPort<Entrega, String> {
    boolean existePorPedido(String pedidoId);

    Optional<Entrega> buscarPorPedido(String pedidoId);

    Paginado<Entrega> buscarEntregasPorMotorista(String motoristaId, int tamanhoPagina, int paginaAtual);

    Paginado<Entrega> buscarEntregasPorStatus(StatusEntrega status, int tamanhoPagina, int paginaAtual);
}
