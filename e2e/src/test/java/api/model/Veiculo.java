package api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Veiculo(String placa, String modelo, String marca,
                      BigDecimal capacidadeCarga, String status) {}
