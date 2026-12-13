package api.support;

import api.model.ItemPedido;
import api.model.Pedido;

import java.util.List;

public final class PedidoFactory {

    private PedidoFactory() {}

    public static Pedido comItem(String clienteId, String produtoId, int quantidade) {
        return new Pedido(clienteId, "Pedido criado pelos testes de API",
                List.of(new ItemPedido(produtoId, quantidade)));
    }

    public static Pedido semItens(String clienteId) {
        return new Pedido(clienteId, "Pedido sem itens", List.of());
    }
}
