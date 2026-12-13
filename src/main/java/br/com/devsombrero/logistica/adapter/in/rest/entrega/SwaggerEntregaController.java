package br.com.devsombrero.logistica.adapter.in.rest.entrega;

import br.com.devsombrero.logistica.adapter.in.dto.RequisicaoAtualizacaoEntrega;
import br.com.devsombrero.logistica.adapter.in.dto.RequisicaoCadastroEntrega;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Entregas", description = "Cadastro, consulta, saída, conclusão e cancelamento de entregas")
public interface SwaggerEntregaController {

    @Operation(
            summary = "Cadastrar entrega",
            description = "Associa um pedido a um motorista e um veículo, com status AGUARDANDO. "
                    + "Se o endereço não for informado, usa o endereço do cliente do pedido."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Entrega cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Pedido, cliente, motorista ou veículo não encontrado"),
            @ApiResponse(responseCode = "422", description = "Pedido já possui entrega, pedido cancelado, "
                    + "motorista inativo ou veículo indisponível")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoEntrega cadastrar(@RequestBody @Valid RequisicaoCadastroEntrega request);

    @Operation(summary = "Buscar entrega por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega encontrada"),
            @ApiResponse(responseCode = "404", description = "Entrega não encontrada")
    })
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoEntrega buscarPorId(
            @Parameter(description = "ID da entrega", example = "665f1e4a8a4b2c1d3e4f5b10")
            @PathVariable String id
    );

    @Operation(summary = "Buscar entrega de um pedido")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega do pedido encontrada"),
            @ApiResponse(responseCode = "404", description = "Entrega do pedido não encontrada")
    })
    @GetMapping("/pedido/{pedidoId}")
    @ResponseStatus(HttpStatus.OK)
    RetornoEntrega buscarPorPedido(
            @Parameter(description = "ID do pedido", example = "665f1d3f8a4b2c1d3e4f5a99")
            @PathVariable String pedidoId
    );

    @Operation(summary = "Listar entregas", description = "Lista paginada, ordenada pela data de criação (mais recentes primeiro).")
    @ApiResponse(responseCode = "200", description = "Página de entregas retornada")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    Paginado<RetornoEntrega> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanhoPagina,
            @Parameter(description = "Número da página, iniciando em 0", example = "0")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Listar entregas de um motorista")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de entregas do motorista retornada"),
            @ApiResponse(responseCode = "404", description = "Motorista não encontrado")
    })
    @GetMapping("/motorista/{motoristaId}")
    @ResponseStatus(HttpStatus.OK)
    Paginado<RetornoEntrega> buscarPorMotorista(
            @Parameter(description = "ID do motorista", example = "665f1c2a8a4b2c1d3e4f5a10")
            @PathVariable String motoristaId,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanhoPagina,
            @Parameter(description = "Número da página, iniciando em 0", example = "0")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Listar entregas por status")
    @ApiResponse(responseCode = "200", description = "Página de entregas com o status informado")
    @GetMapping("/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    Paginado<RetornoEntrega> buscarPorStatus(
            @Parameter(description = "Status da entrega", example = "AGUARDANDO")
            @PathVariable StatusEntrega status,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanhoPagina,
            @Parameter(description = "Número da página, iniciando em 0", example = "0")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(
            summary = "Editar entrega",
            description = "Altera motorista, veículo, endereço ou observação. Permitido apenas para entregas AGUARDANDO."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Entrega, motorista ou veículo não encontrado"),
            @ApiResponse(responseCode = "422", description = "Entrega não pode ser editada no status atual, "
                    + "motorista inativo ou veículo indisponível")
    })
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoEntrega atualizar(
            @Parameter(description = "ID da entrega", example = "665f1e4a8a4b2c1d3e4f5b10")
            @PathVariable String id,
            @RequestBody @Valid RequisicaoAtualizacaoEntrega request
    );

    @Operation(
            summary = "Iniciar entrega",
            description = "Registra a saída: status EM_TRANSITO, data de saída preenchida e veículo alterado para EM_USO."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega em trânsito"),
            @ApiResponse(responseCode = "404", description = "Entrega ou veículo não encontrado"),
            @ApiResponse(responseCode = "422", description = "Entrega não está AGUARDANDO ou veículo não está DISPONIVEL")
    })
    @PatchMapping("/{id}/iniciar")
    @ResponseStatus(HttpStatus.OK)
    RetornoEntrega iniciar(
            @Parameter(description = "ID da entrega", example = "665f1e4a8a4b2c1d3e4f5b10")
            @PathVariable String id
    );

    @Operation(
            summary = "Concluir entrega",
            description = "Registra a conclusão: status ENTREGUE, data de entrega preenchida e veículo liberado (DISPONIVEL)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega concluída"),
            @ApiResponse(responseCode = "404", description = "Entrega não encontrada"),
            @ApiResponse(responseCode = "422", description = "Entrega não está EM_TRANSITO")
    })
    @PatchMapping("/{id}/concluir")
    @ResponseStatus(HttpStatus.OK)
    RetornoEntrega concluir(
            @Parameter(description = "ID da entrega", example = "665f1e4a8a4b2c1d3e4f5b10")
            @PathVariable String id
    );

    @Operation(
            summary = "Cancelar entrega",
            description = "Altera o status para CANCELADA. Permitido para entregas AGUARDANDO ou EM_TRANSITO; "
                    + "se estava em trânsito, o veículo é liberado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega cancelada"),
            @ApiResponse(responseCode = "404", description = "Entrega não encontrada"),
            @ApiResponse(responseCode = "422", description = "Entrega não pode ser cancelada no status atual")
    })
    @PatchMapping("/{id}/cancelar")
    @ResponseStatus(HttpStatus.OK)
    RetornoEntrega cancelar(
            @Parameter(description = "ID da entrega", example = "665f1e4a8a4b2c1d3e4f5b10")
            @PathVariable String id
    );
}
