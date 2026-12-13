package api.steps;

import api.context.ContextoApi;
import api.model.Cliente;
import api.support.ClienteFactory;
import api.support.Specs;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

public class ClienteSteps {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ContextoApi ctx;

    public ClienteSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que existe um cliente cadastrado")
    public void existeCliente() {
        cadastrarClienteValido();
        ctx.getResposta().then().statusCode(201);
    }

    @Quando("eu cadastrar um cliente válido")
    public void cadastrarClienteValido() {
        cadastrar(ClienteFactory.valido());
    }

    @Quando("eu cadastrar outro cliente com o mesmo e-mail")
    public void cadastrarComMesmoEmail() {
        Cliente existente = ctx.recuperar("cliente");
        ctx.setResposta(Specs.requisicao()
                .body(ClienteFactory.comEmail(existente.email()))
                .when()
                .post("/v1/clientes"));
    }

    @Quando("eu cadastrar um cliente sem o campo {string}")
    public void cadastrarSemCampo(String campo) {
        Map<String, Object> corpo = MAPPER.convertValue(ClienteFactory.valido(), new TypeReference<>() {});
        corpo.remove(campo);
        ctx.setResposta(Specs.requisicao()
                .body(corpo)
                .when()
                .post("/v1/clientes"));
    }

    @Quando("eu buscar o cliente pelo id")
    public void buscarPorId() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("cliente"))
                .when()
                .get("/v1/clientes/{id}"));
    }

    @Quando("eu buscar o cliente de id {string}")
    public void buscarPorIdInformado(String id) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", id)
                .when()
                .get("/v1/clientes/{id}"));
    }

    @Quando("eu buscar o cliente pelo e-mail")
    public void buscarPorEmail() {
        Cliente cliente = ctx.recuperar("cliente");
        ctx.setResposta(Specs.requisicao()
                .queryParam("email", cliente.email())
                .when()
                .get("/v1/clientes/email"));
    }

    @Quando("eu buscar o cliente pelo documento")
    public void buscarPorDocumento() {
        Cliente cliente = ctx.recuperar("cliente");
        ctx.setResposta(Specs.requisicao()
                .queryParam("documento", cliente.documento())
                .when()
                .get("/v1/clientes/documento"));
    }

    @Quando("eu atualizar o telefone do cliente para {string}")
    public void atualizarTelefone(String telefone) {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("cliente"))
                .body(Map.of("telefone", telefone))
                .when()
                .patch("/v1/clientes/{id}"));
    }

    @Quando("eu excluir o cliente")
    public void excluir() {
        ctx.setResposta(Specs.requisicao()
                .pathParam("id", ctx.id("cliente"))
                .when()
                .delete("/v1/clientes/{id}"));
    }

    @Quando("eu listar os clientes com {int} itens por página")
    public void listar(int tamanho) {
        ctx.setResposta(Specs.requisicao()
                .queryParam("tamanhoPagina", tamanho)
                .queryParam("paginaAtual", 0)
                .when()
                .get("/v1/clientes"));
    }

    @Entao("a resposta deve ser do cliente cadastrado")
    public void validarClienteCadastrado() {
        Cliente cliente = ctx.recuperar("cliente");
        ctx.getResposta().then()
                .body("id", equalTo(ctx.id("cliente")))
                .body("email", equalTo(cliente.email()))
                .body("documento", equalTo(cliente.documento()));
    }

    @Entao("o e-mail do cliente não deve ter mudado")
    public void emailNaoMudou() {
        Cliente cliente = ctx.recuperar("cliente");
        ctx.getResposta().then().body("email", equalTo(cliente.email()));
    }

    private void cadastrar(Cliente cliente) {
        ctx.setResposta(Specs.requisicao()
                .body(cliente)
                .when()
                .post("/v1/clientes"));
        if (ctx.getResposta().statusCode() == 201) {
            ctx.guardarId("cliente", ctx.getResposta().path("id"));
            ctx.guardar("cliente", cliente);
        }
    }
}
