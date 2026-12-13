package api.steps;

import api.context.ContextoApi;
import api.support.PedidoFactory;
import api.support.Specs;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;

public class PedidoSteps {

    private final ContextoApi ctx;

    public PedidoSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que existe um pedido pendente")
    public void existePedidoPendente() {
        cadastrarPedido(1);
        ctx.getResposta().then().statusCode(201);
    }

    @Dado("que o pedido foi cancelado")
    public void pedidoCancelado() {
        cancelar();
        ctx.getResposta().then().statusCode(200);
    }

    @Quando("eu cadastrar um pedido com {int} unidade(s) do produto")
    public void cadastrarPedido(int quantidade) {
        ctx.setResposta(Specs.requisicao()
                .body(PedidoFactory.comItem(ctx.id("cliente"), ctx.id("produto"), quantidade))
                .when()
                .post("/v1/pedidos"));
        if (ctx.getResposta().statusCode() == 201) {
            ctx.guardarId("pedido", ctx.getResposta().path("id"));
        }
    }

    @Quando("eu cadastrar um pedido para o cliente {string}")
    public void cadastrarParaCliente(String clienteId) {
        ctx.setResposta(Specs.requisicao()
                .body(PedidoFactory.comItem(clienteId, ctx.id("produto"), 1))
                .when()
                .post("/v1/pedidos"));
    }

    @Quando("eu cadastrar um pedido sem itens")
    public void cadastrarSemItens() {
        ctx.setResposta(Specs.requisicao()
                .body(PedidoFactory.semItens(ctx.id("cliente")))
                .when()
                .post("/v1/pedidos"));
    }

    @Quando("eu buscar o pedido pelo id")
    public void buscarPorId() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("pedido"))
                .when()
                .get("/v1/pedidos/{id}"));
    }

    @Quando("eu listar os pedidos do cliente")
    public void listarDoCliente() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("clienteId", ctx.id("cliente"))
                .queryParam("tamanhoPagina", 10)
                .queryParam("paginaAtual", 0)
                .when()
                .get("/v1/pedidos/cliente/{clienteId}"));
    }

    @Quando("eu listar os pedidos com status {string}")
    public void listarPorStatus(String status) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("status", status)
                .queryParam("tamanhoPagina", 10)
                .queryParam("paginaAtual", 0)
                .when()
                .get("/v1/pedidos/status/{status}"));
    }

    @Quando("eu cancelar o pedido")
    public void cancelar() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("pedido"))
                .when()
                .patch("/v1/pedidos/{id}/cancelar"));
    }

    @Entao("o valor total do pedido deve ser {string}")
    public void validarValorTotal(String valor) {
        BigDecimal total = new BigDecimal(ctx.getResposta().jsonPath().getString("valorTotal"));
        assertThat(total, comparesEqualTo(new BigDecimal(valor)));
    }

    @Entao("o status do pedido deve ser {string}")
    public void validarStatus(String status) {
        ctx.getResposta().then().body("statusPedido", equalTo(status));
    }
}
