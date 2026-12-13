package api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Produto(String sku, String nome, String descricao, BigDecimal peso,
                      BigDecimal altura, BigDecimal largura, BigDecimal comprimento, BigDecimal valor) {}
