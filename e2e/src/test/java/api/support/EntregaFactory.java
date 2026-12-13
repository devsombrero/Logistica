package api.support;

import api.model.Entrega;

public final class EntregaFactory {

    private EntregaFactory() {}

    public static Entrega semEndereco(String pedidoId, String motoristaId, String veiculoId) {
        return new Entrega(pedidoId, motoristaId, veiculoId, null, null, null,
                "Entrega criada pelos testes de API");
    }
}
