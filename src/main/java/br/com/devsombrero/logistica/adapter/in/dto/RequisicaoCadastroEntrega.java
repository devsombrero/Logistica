package br.com.devsombrero.logistica.adapter.in.dto;

import br.com.devsombrero.logistica.domain.model.Entrega;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "RequisicaoCadastroEntrega", description = "Dados para cadastro da entrega de um pedido")
public record RequisicaoCadastroEntrega(
        @Schema(description = "ID do pedido", example = "665f1d3f8a4b2c1d3e4f5a99")
        @NotBlank(message = "O pedido é obrigatório")
        String pedidoId,

        @Schema(description = "ID do motorista", example = "665f1c2a8a4b2c1d3e4f5a10")
        @NotBlank(message = "O motorista é obrigatório")
        String motoristaId,

        @Schema(description = "ID do veículo", example = "665f1c9b8a4b2c1d3e4f5a20")
        @NotBlank(message = "O veículo é obrigatório")
        String veiculoId,

        @Schema(description = "Endereço de entrega. Se omitido, usa o endereço do cliente do pedido.",
                example = "Rua das Flores, 100")
        @Size(max = 200, message = "O endereço deve ter no máximo 200 caracteres")
        String enderecoEntrega,

        @Schema(description = "Cidade da entrega", example = "Recife")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String cidade,

        @Schema(description = "UF da entrega", example = "PE")
        @Size(min = 2, max = 2, message = "O estado deve ter 2 caracteres")
        String estado,

        @Schema(description = "Observação da entrega", example = "Entregar na portaria")
        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String observacao
) {
    public Entrega toDomain() {
        return new Entrega(null, pedidoId, motoristaId, veiculoId, enderecoEntrega, cidade, estado,
                null, null, null, observacao, null, null);
    }
}
