package br.com.devsombrero.logistica.support;

import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;

import java.time.LocalDateTime;

public final class EntregaFixture {

    public static final String ID = "aa5f1c2e9b1e8a3d4c5b6a9d";
    public static final String PEDIDO_ID = PedidoFixture.ID;
    public static final String MOTORISTA_ID = MotoristaFixture.ID;
    public static final String VEICULO_ID = VeiculoFixture.ID;
    public static final String ENDERECO = "Rua das Flores, 100";
    public static final String CIDADE = "Recife";
    public static final String ESTADO = "PE";
    public static final String OBSERVACAO = "Entregar na portaria";
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 3, 2, 14, 0);

    private EntregaFixture() {
    }

    public static Entrega entrega(StatusEntrega status) {
        return new Entrega(
                ID,
                PEDIDO_ID,
                MOTORISTA_ID,
                VEICULO_ID,
                ENDERECO,
                CIDADE,
                ESTADO,
                status == StatusEntrega.AGUARDANDO ? null : DATA,
                status == StatusEntrega.ENTREGUE ? DATA : null,
                status,
                OBSERVACAO,
                DATA,
                DATA
        );
    }

    public static Entrega entregaSalva() {
        return entrega(StatusEntrega.AGUARDANDO);
    }

    public static Entrega requisicaoCadastro() {
        return new Entrega(null, PEDIDO_ID, MOTORISTA_ID, VEICULO_ID, ENDERECO, CIDADE, ESTADO,
                null, null, null, OBSERVACAO, null, null);
    }

    public static Entrega requisicaoAtualizacao(String motoristaId, String veiculoId) {
        return new Entrega(null, null, motoristaId, veiculoId, null, null, null,
                null, null, null, OBSERVACAO, null, null);
    }

    public static RetornoEntrega retornoEntrega() {
        return RetornoEntrega.toResponse(entregaSalva());
    }
}
