package br.com.devsombrero.logistica.domain.service;

import br.com.devsombrero.logistica.application.port.in.entrega.*;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntregaServiceImpl implements EntregaService {

    private final BuscarEntregaInputPort buscarEntregaInputPort;
    private final BuscarEntregaPaginadoInputPort buscarEntregaPaginadoInputPort;
    private final CadastrarEntregaInputPort cadastrarEntregaInputPort;
    private final AtualizarEntregaInputPort atualizarEntregaInputPort;
    private final IniciarEntregaInputPort iniciarEntregaInputPort;
    private final ConcluirEntregaInputPort concluirEntregaInputPort;
    private final CancelarEntregaInputPort cancelarEntregaInputPort;

    @Override
    public Paginado<RetornoEntrega> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return this.buscarEntregaPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public Paginado<RetornoEntrega> buscarPorMotorista(String motoristaId, int tamanhoPagina, int paginaAtual) {
        return this.buscarEntregaPaginadoInputPort.buscarPorMotorista(motoristaId, tamanhoPagina, paginaAtual);
    }

    @Override
    public Paginado<RetornoEntrega> buscarPorStatus(StatusEntrega status, int tamanhoPagina, int paginaAtual) {
        return this.buscarEntregaPaginadoInputPort.buscarPorStatus(status, tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoEntrega buscarPorId(String id) {
        return this.buscarEntregaInputPort.buscarPorId(id);
    }

    @Override
    public RetornoEntrega buscarPorPedido(String pedidoId) {
        return this.buscarEntregaInputPort.buscarPorPedido(pedidoId);
    }

    @Override
    public RetornoEntrega cadastrar(Entrega entrega) {
        return this.cadastrarEntregaInputPort.cadastrar(entrega);
    }

    @Override
    public RetornoEntrega atualizar(String id, Entrega entrega) {
        return this.atualizarEntregaInputPort.atualizar(id, entrega);
    }

    @Override
    public RetornoEntrega iniciar(String id) {
        return this.iniciarEntregaInputPort.iniciar(id);
    }

    @Override
    public RetornoEntrega concluir(String id) {
        return this.concluirEntregaInputPort.concluir(id);
    }

    @Override
    public RetornoEntrega cancelar(String id) {
        return this.cancelarEntregaInputPort.cancelar(id);
    }
}
