package br.com.devsombrero.logistica.adapter.in.rest.entrega;

import br.com.devsombrero.logistica.adapter.in.dto.RequisicaoAtualizacaoEntrega;
import br.com.devsombrero.logistica.adapter.in.dto.RequisicaoCadastroEntrega;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import br.com.devsombrero.logistica.domain.service.EntregaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/entregas")
@RequiredArgsConstructor
public class EntregaController implements SwaggerEntregaController {

    private final EntregaService entregaService;

    @Override
    public RetornoEntrega cadastrar(RequisicaoCadastroEntrega request) {
        return this.entregaService.cadastrar(request.toDomain());
    }

    @Override
    public RetornoEntrega buscarPorId(String id) {
        return this.entregaService.buscarPorId(id);
    }

    @Override
    public RetornoEntrega buscarPorPedido(String pedidoId) {
        return this.entregaService.buscarPorPedido(pedidoId);
    }

    @Override
    public Paginado<RetornoEntrega> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return this.entregaService.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public Paginado<RetornoEntrega> buscarPorMotorista(String motoristaId, int tamanhoPagina, int paginaAtual) {
        return this.entregaService.buscarPorMotorista(motoristaId, tamanhoPagina, paginaAtual);
    }

    @Override
    public Paginado<RetornoEntrega> buscarPorStatus(StatusEntrega status, int tamanhoPagina, int paginaAtual) {
        return this.entregaService.buscarPorStatus(status, tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoEntrega atualizar(String id, RequisicaoAtualizacaoEntrega request) {
        return this.entregaService.atualizar(id, request.toDomain());
    }

    @Override
    public RetornoEntrega iniciar(String id) {
        return this.entregaService.iniciar(id);
    }

    @Override
    public RetornoEntrega concluir(String id) {
        return this.entregaService.concluir(id);
    }

    @Override
    public RetornoEntrega cancelar(String id) {
        return this.entregaService.cancelar(id);
    }
}
