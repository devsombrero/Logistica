package api.steps;

import api.context.ContextoApi;
import api.model.Motorista;
import api.support.MotoristaFactory;
import api.support.Specs;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

public class MotoristaSteps {

    private final ContextoApi ctx;

    public MotoristaSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que existe um motorista cadastrado com status {string}")
    public void existeMotoristaComStatus(String status) {
        cadastrar(MotoristaFactory.comStatus(status));
        ctx.getResposta().then().statusCode(201);
    }

    @Quando("eu cadastrar um motorista válido")
    public void cadastrarMotoristaValido() {
        cadastrar(MotoristaFactory.valido());
    }

    @Quando("eu cadastrar outro motorista com o mesmo CPF")
    public void cadastrarMesmoCpf() {
        Motorista existente = ctx.recuperar("motorista");
        ctx.setResposta(Specs.requisicao()
                .body(MotoristaFactory.comCpf(existente.cpf()))
                .when()
                .post("/v1/motoristas"));
    }

    @Quando("eu cadastrar um motorista com a CNH vencida em {string}")
    public void cadastrarCnhVencida(String validade) {
        ctx.setResposta(Specs.requisicao()
                .body(MotoristaFactory.comValidadeCnh(validade))
                .when()
                .post("/v1/motoristas"));
    }

    @Quando("eu buscar o motorista pelo CPF")
    public void buscarPorCpf() {
        Motorista motorista = ctx.recuperar("motorista");
        ctx.setResposta(Specs.requisicao()
                .queryParam("cpf", motorista.cpf())
                .when()
                .get("/v1/motoristas/cpf"));
    }

    @Quando("eu buscar o motorista pela CNH")
    public void buscarPorCnh() {
        Motorista motorista = ctx.recuperar("motorista");
        ctx.setResposta(Specs.requisicao()
                .queryParam("cnh", motorista.cnh())
                .when()
                .get("/v1/motoristas/cnh"));
    }

    @Quando("eu alterar o status do motorista para {string}")
    public void alterarStatus(String status) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("motorista"))
                .body(Map.of("status", status))
                .when()
                .patch("/v1/motoristas/{id}"));
    }

    @Entao("a resposta deve ser do motorista cadastrado")
    public void validarMotorista() {
        Motorista motorista = ctx.recuperar("motorista");
        ctx.getResposta().then()
                .body("id", equalTo(ctx.id("motorista")))
                .body("cpf", equalTo(motorista.cpf()))
                .body("cnh", equalTo(motorista.cnh()));
    }

    private void cadastrar(Motorista motorista) {
        ctx.setResposta(Specs.requisicao()
                .body(motorista)
                .when()
                .post("/v1/motoristas"));
        if (ctx.getResposta().statusCode() == 201) {
            ctx.guardarId("motorista", ctx.getResposta().path("id"));
            ctx.guardar("motorista", motorista);
        }
    }
}
