package api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Cliente(String nome, String documento, String telefone, String email,
                      String endereco, String cidade, String estado) {}
