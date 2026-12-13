package br.com.devsombrero.logistica.application.port.in.entrega;

import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Paginado;

public interface BuscarEntregaPaginadoInputPort {
    Paginado<RetornoEntrega> buscarPaginado(int tamanhoPagina, int paginaAtual);

    Paginado<RetornoEntrega> buscarPorMotorista(String motoristaId, int tamanhoPagina, int paginaAtual);

    Paginado<RetornoEntrega> buscarPorStatus(StatusEntrega status, int tamanhoPagina, int paginaAtual);
}
