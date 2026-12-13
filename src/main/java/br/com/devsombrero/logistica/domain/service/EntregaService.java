package br.com.devsombrero.logistica.domain.service;

import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;

public interface EntregaService {
    Paginado<RetornoEntrega> buscarPaginado(int tamanhoPagina, int paginaAtual);

    Paginado<RetornoEntrega> buscarPorMotorista(String motoristaId, int tamanhoPagina, int paginaAtual);

    Paginado<RetornoEntrega> buscarPorStatus(StatusEntrega status, int tamanhoPagina, int paginaAtual);

    RetornoEntrega buscarPorId(String id);

    RetornoEntrega buscarPorPedido(String pedidoId);

    RetornoEntrega cadastrar(Entrega entrega);

    RetornoEntrega atualizar(String id, Entrega entrega);

    RetornoEntrega iniciar(String id);

    RetornoEntrega concluir(String id);

    RetornoEntrega cancelar(String id);
}
