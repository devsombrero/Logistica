package api.steps;

import api.context.ContextoApi;
import api.model.Produto;
import api.support.ProdutoFactory;
import api.support.Specs;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.math.BigDecimal;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;

public class ProdutoSteps {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ContextoApi ctx;

    public ProdutoSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que existe um produto cadastrado com valor {string}")
    public void existeProdutoComValor(String valor) {
        cadastrar(ProdutoFactory.comValor(new BigDecimal(valor)));
        ctx.getResposta().then().statusCode(201);
    }

    @Dado("que existe um produto cadastrado")
    public void existeProduto() {
        cadastrarProdutoValido();
        ctx.getResposta().then().statusCode(201);
    }

    @Quando("eu cadastrar um produto válido")
    public void cadastrarProdutoValido() {
        cadastrar(ProdutoFactory.valido());
    }

    @Quando("eu cadastrar outro produto com o mesmo SKU")
    public void cadastrarMesmoSku() {
        Produto existente = ctx.recuperar("produto");
        ctx.setResposta(Specs.requisicao()
                .body(ProdutoFactory.comSku(existente.sku()))
                .when()
                .post("/v1/produtos"));
    }

    @Quando("eu cadastrar um produto com {string} igual a {string}")
    public void cadastrarComCampo(String campo, String valor) {
        Map<String, Object> corpo = MAPPER.convertValue(ProdutoFactory.valido(), new TypeReference<>() {});
        corpo.put(campo, new BigDecimal(valor));
        ctx.setResposta(Specs.requisicao()
                .body(corpo)
                .when()
                .post("/v1/produtos"));
    }

    @Quando("eu buscar o produto pelo SKU")
    public void buscarPorSku() {
        Produto produto = ctx.recuperar("produto");
        ctx.setResposta(Specs.requisicao()
                .pathParam("sku", produto.sku())
                .when()
                .get("/v1/produtos/sku/{sku}"));
    }

    @Quando("eu buscar o produto pelo id")
    public void buscarPorId() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("produto"))
                .when()
                .get("/v1/produtos/{id}"));
    }

    @Quando("eu atualizar o nome do produto para {string}")
    public void atualizarNome(String nome) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("produto"))
                .body(Map.of("nome", nome))
                .when()
                .patch("/v1/produtos/{id}"));
    }

    @Quando("eu atualizar o nome do produto para {string} mantendo o SKU")
    public void atualizarNomeMantendoSku(String nome) {
        Produto produto = ctx.recuperar("produto");
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("produto"))
                .body(Map.of("nome", nome, "sku", produto.sku()))
                .when()
                .patch("/v1/produtos/{id}"));
    }

    @Quando("eu atualizar a largura do produto para {string}")
    public void atualizarLargura(String largura) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("produto"))
                .body(Map.of("largura", new BigDecimal(largura)))
                .when()
                .patch("/v1/produtos/{id}"));
    }

    @Quando("eu excluir o produto")
    public void excluir() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("produto"))
                .when()
                .delete("/v1/produtos/{id}"));
    }

    @Entao("a resposta deve ser do produto cadastrado")
    public void validarProduto() {
        Produto produto = ctx.recuperar("produto");
        ctx.getResposta().then()
                .body("id", equalTo(ctx.id("produto")))
                .body("sku", equalTo(produto.sku()));
    }

    @Entao("o SKU do produto não deve ter mudado")
    public void skuNaoMudou() {
        Produto produto = ctx.recuperar("produto");
        ctx.getResposta().then().body("sku", equalTo(produto.sku()));
    }

    @Entao("as dimensões do produto não devem ter mudado")
    public void dimensoesNaoMudaram() {
        Produto produto = ctx.recuperar("produto");
        assertThat(numero("peso"), comparesEqualTo(produto.peso()));
        assertThat(numero("altura"), comparesEqualTo(produto.altura()));
        assertThat(numero("largura"), comparesEqualTo(produto.largura()));
        assertThat(numero("comprimento"), comparesEqualTo(produto.comprimento()));
    }

    @Entao("a largura do produto deve ser {string}")
    public void validarLargura(String largura) {
        assertThat(numero("largura"), comparesEqualTo(new BigDecimal(largura)));
    }

    private BigDecimal numero(String campo) {
        return new BigDecimal(ctx.getResposta().jsonPath().getString(campo));
    }

    private void cadastrar(Produto produto) {
        ctx.setResposta(Specs.requisicao()
                .body(produto)
                .when()
                .post("/v1/produtos"));
        if (ctx.getResposta().statusCode() == 201) {
            ctx.guardarId("produto", ctx.getResposta().path("id"));
            ctx.guardar("produto", produto);
        }
    }
}
