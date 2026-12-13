package api.steps;

import api.context.ContextoApi;
import api.model.Veiculo;
import api.support.Specs;
import api.support.VeiculoFactory;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

public class VeiculoSteps {

    private final ContextoApi ctx;

    public VeiculoSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que existe um veículo cadastrado com status {string}")
    public void existeVeiculoComStatus(String status) {
        cadastrar(VeiculoFactory.comStatus(status));
        ctx.getResposta().then().statusCode(201);
    }

    @Quando("eu cadastrar um veículo válido")
    public void cadastrarVeiculoValido() {
        cadastrar(VeiculoFactory.valido());
    }

    @Quando("eu cadastrar outro veículo com a mesma placa")
    public void cadastrarMesmaPlaca() {
        Veiculo existente = ctx.recuperar("veiculo");
        ctx.setResposta(Specs.requisicao()
                .body(VeiculoFactory.comPlaca(existente.placa()))
                .when()
                .post("/v1/veiculos"));
    }

    @Quando("eu buscar o veículo pela placa")
    public void buscarPorPlaca() {
        Veiculo veiculo = ctx.recuperar("veiculo");
        ctx.setResposta(Specs.requisicao()
                .pathParam("placa", veiculo.placa())
                .when()
                .get("/v1/veiculos/placa/{placa}"));
    }

    @Quando("eu alterar o status do veículo para {string}")
    public void alterarStatus(String status) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("veiculo"))
                .body(Map.of("status", status))
                .when()
                .patch("/v1/veiculos/{id}"));
    }

    @Dado("que o veículo foi enviado para manutenção")
    public void veiculoEmManutencao() {
        alterarStatus("MANUTENCAO");
        ctx.getResposta().then().statusCode(200);
    }

    @Quando("eu listar os veículos com status {string}")
    public void listarPorStatus(String status) {
        ctx.setResposta(Specs.requisicao()
                .queryParam("status", status)
                .queryParam("tamanhoPagina", 50)
                .queryParam("paginaAtual", 0)
                .when()
                .get("/v1/veiculos"));
    }

    @Entao("a resposta deve ser do veículo cadastrado")
    public void validarVeiculo() {
        Veiculo veiculo = ctx.recuperar("veiculo");
        ctx.getResposta().then()
                .body("id", equalTo(ctx.id("veiculo")))
                .body("placa", equalTo(veiculo.placa()));
    }

    @Entao("a placa do veículo não deve ter mudado")
    public void placaNaoMudou() {
        Veiculo veiculo = ctx.recuperar("veiculo");
        ctx.getResposta().then().body("placa", equalTo(veiculo.placa()));
    }

    @Entao("o veículo deve estar com status {string}")
    public void veiculoComStatus(String status) {
        Specs.requisicao()
                .pathParam("id", ctx.id("veiculo"))
                .when()
                .get("/v1/veiculos/{id}")
                .then()
                .statusCode(200)
                .body("status", equalTo(status));
    }

    private void cadastrar(Veiculo veiculo) {
        ctx.setResposta(Specs.requisicao()
                .body(veiculo)
                .when()
                .post("/v1/veiculos"));
        if (ctx.getResposta().statusCode() == 201) {
            ctx.guardarId("veiculo", ctx.getResposta().path("id"));
            ctx.guardar("veiculo", veiculo);
        }
    }
}
