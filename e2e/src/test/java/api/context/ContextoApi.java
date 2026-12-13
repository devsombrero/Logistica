package api.context;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class ContextoApi {

    private Response resposta;
    private final Map<String, String> ids = new HashMap<>();
    private final Map<String, Object> dados = new HashMap<>();

    public Response getResposta() { return resposta; }
    public void setResposta(Response r) { this.resposta = r; }

    public void guardarId(String recurso, String id) { ids.put(recurso, id); }
    public String id(String recurso) {
        String id = ids.get(recurso);
        if (id == null) {
            throw new IllegalStateException("Nenhum " + recurso + " foi criado neste cenário");
        }
        return id;
    }

    public void guardar(String chave, Object valor) { dados.put(chave, valor); }
    @SuppressWarnings("unchecked")
    public <T> T recuperar(String chave) { return (T) dados.get(chave); }
}
