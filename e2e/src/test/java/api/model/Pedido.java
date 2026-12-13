package api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Pedido(String clienteId, String observacao, List<ItemPedido> itens) {}
