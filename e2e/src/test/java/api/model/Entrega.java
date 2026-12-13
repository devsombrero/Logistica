package api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Entrega(String pedidoId, String motoristaId, String veiculoId,
                      String enderecoEntrega, String cidade, String estado, String observacao) {}
