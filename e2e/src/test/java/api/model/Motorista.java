package api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Motorista(String nome, String cpf, String telefone, String cnh,
                        String validadeCnh, String status) {}
