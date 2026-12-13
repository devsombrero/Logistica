package api.steps;

import api.context.ContextoApi;
import api.support.Specs;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

public class ComumSteps {

    private final ContextoApi ctx;

    public ComumSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que a API está disponível")
    public void apiDisponivel() {
        Specs.requisicao()
                .when()
                .get("/v3/api-docs")
                .then()
                .spec(Specs.respostaRapida())
                .statusCode(200);
    }

    @Entao("o status da resposta deve ser {int}")
    public void validarStatus(int status) {
        ctx.getResposta().then().statusCode(status);
    }

    @Entao("a resposta deve seguir o contrato {string}")
    public void validarContrato(String nome) {
        ctx.getResposta().then()
                .body(matchesJsonSchemaInClasspath("schemas/" + nome + ".json"));
    }

    @Entao("a resposta deve conter um id")
    public void validarId() {
        ctx.getResposta().then().body("id", notNullValue());
    }

    @Entao("o campo {string} deve ser {string}")
    public void validarCampo(String campo, String valor) {
        ctx.getResposta().then().body(campo, equalTo(valor));
    }

    @Entao("a mensagem de erro deve ser {string}")
    public void validarMensagem(String mensagem) {
        ctx.getResposta().then()
                .body(matchesJsonSchemaInClasspath("schemas/erro.json"))
                .body("mensagem", equalTo(mensagem));
    }

    @Entao("os detalhes do erro devem conter {string}")
    public void validarDetalhe(String detalhe) {
        ctx.getResposta().then().body("detalhes", hasItem(detalhe));
    }

    @Entao("a página deve ter no máximo {int} itens")
    public void validarTamanhoPagina(int tamanho) {
        ctx.getResposta().then()
                .body("conteudo.size()", lessThanOrEqualTo(tamanho))
                .body("tamanhoPagina", equalTo(tamanho));
    }

    @Entao("todos os itens da página devem ter {string} igual a {string}")
    public void validarItensPagina(String campo, String valor) {
        int quantidade = ctx.getResposta().path("conteudo.size()");
        ctx.getResposta().then()
                .body("conteudo." + campo, hasSize(quantidade))
                .body("conteudo." + campo, quantidade == 0 ? hasSize(0) : hasItems(valor))
                .body("conteudo.findAll { it." + campo + " != '" + valor + "' }", hasSize(0));
    }

    @Entao("a página deve conter o {word} criado")
    public void validarPaginaContem(String recurso) {
        ctx.getResposta().then().body("conteudo.id", hasItem(ctx.id(recurso)));
    }
}
