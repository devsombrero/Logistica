package br.com.devsombrero.logistica.adapter.in.dto;

import br.com.devsombrero.logistica.domain.model.Entrega;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(name = "RequisicaoAtualizacaoEntrega", description = "Dados editáveis da entrega enquanto AGUARDANDO")
public record RequisicaoAtualizacaoEntrega(
        @Schema(description = "Novo motorista", example = "665f1c2a8a4b2c1d3e4f5a10")
        String motoristaId,

        @Schema(description = "Novo veículo", example = "665f1c9b8a4b2c1d3e4f5a20")
        String veiculoId,

        @Schema(description = "Novo endereço de entrega", example = "Rua das Flores, 100")
        @Size(max = 200, message = "O endereço deve ter no máximo 200 caracteres")
        String enderecoEntrega,

        @Schema(description = "Nova cidade", example = "Recife")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String cidade,

        @Schema(description = "Nova UF", example = "PE")
        @Size(min = 2, max = 2, message = "O estado deve ter 2 caracteres")
        String estado,

        @Schema(description = "Nova observação", example = "Entregar na portaria")
        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String observacao
) {
    public Entrega toDomain() {
        return new Entrega(null, null, motoristaId, veiculoId, enderecoEntrega, cidade, estado,
                null, null, null, observacao, null, null);
    }
}
