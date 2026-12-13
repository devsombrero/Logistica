package api.steps;

import api.context.ContextoApi;
import api.model.Cliente;
import api.support.EntregaFactory;
import api.support.Specs;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

public class EntregaSteps {

    private final ContextoApi ctx;

    public EntregaSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que existe uma entrega aguardando saída")
    public void existeEntregaAguardando() {
        cadastrarEntrega();
        ctx.getResposta().then().statusCode(201);
    }

    @Dado("que a entrega já saiu para entrega")
    public void entregaEmTransito() {
        iniciar();
        ctx.getResposta().then().statusCode(200);
    }

    @Quando("eu cadastrar a entrega do pedido")
    public void cadastrarEntrega() {
        ctx.setResposta(Specs.requisicao()
                .body(EntregaFactory.semEndereco(ctx.id("pedido"), ctx.id("motorista"), ctx.id("veiculo")))
                .when()
                .post("/v1/entregas"));
        if (ctx.getResposta().statusCode() == 201) {
            ctx.guardarId("entrega", ctx.getResposta().path("id"));
        }
    }

    @Quando("eu iniciar a entrega")
    public void iniciar() {
        transicionar("iniciar");
    }

    @Quando("eu concluir a entrega")
    public void concluir() {
        transicionar("concluir");
    }

    @Quando("eu cancelar a entrega")
    public void cancelar() {
        transicionar("cancelar");
    }

    @Quando("eu buscar a entrega do pedido")
    public void buscarPorPedido() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("pedidoId", ctx.id("pedido"))
                .when()
                .get("/v1/entregas/pedido/{pedidoId}"));
    }

    @Quando("eu listar as entregas do motorista")
    public void listarDoMotorista() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("motoristaId", ctx.id("motorista"))
                .queryParam("tamanhoPagina", 10)
                .queryParam("paginaAtual", 0)
                .when()
                .get("/v1/entregas/motorista/{motoristaId}"));
    }

    @Entao("o status da entrega deve ser {string}")
    public void validarStatus(String status) {
        ctx.getResposta().then().body("status", equalTo(status));
    }

    @Entao("o endereço da entrega deve ser o do cliente")
    public void enderecoDoCliente() {
        Cliente cliente = ctx.recuperar("cliente");
        ctx.getResposta().then()
                .body("enderecoEntrega", equalTo(cliente.endereco()))
                .body("cidade", equalTo(cliente.cidade()))
                .body("estado", equalTo(cliente.estado()));
    }

    @Entao("a data de saída deve estar preenchida")
    public void dataSaidaPreenchida() {
        ctx.getResposta().then().body("dataSaida", notNullValue());
    }

    @Entao("a data de entrega deve estar preenchida")
    public void dataEntregaPreenchida() {
        ctx.getResposta().then().body("dataEntrega", notNullValue());
    }

    @Entao("a entrega ainda não deve ter data de saída")
    public void semDataSaida() {
        ctx.getResposta().then()
                .body("dataSaida", nullValue())
                .body("dataEntrega", nullValue());
    }

    @Entao("a resposta deve ser da entrega cadastrada")
    public void validarEntrega() {
        ctx.getResposta().then()
                .body("id", equalTo(ctx.id("entrega")))
                .body("pedidoId", equalTo(ctx.id("pedido")));
    }

    private void transicionar(String acao) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("entrega"))
                .when()
                .patch("/v1/entregas/{id}/" + acao));
    }
}
