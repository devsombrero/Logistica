package br.com.devsombrero.logistica.adapter.out.persistence;

import br.com.devsombrero.logistica.adapter.out.persistence.entrega.EntregaDocument;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;

class EntregaDocumentTest {

    @Test
    void fromDomainEToDomainDevemPreservarCampos() {
        Entrega entrega = entrega(StatusEntrega.ENTREGUE);

        assertThat(EntregaDocument.toDomain(EntregaDocument.fromDomain(entrega))).isEqualTo(entrega);
    }

    @Test
    void atualizarDeveMesclarApenasCamposInformados() {
        EntregaDocument document = EntregaDocument.fromDomain(entregaSalva());
        LocalDateTime saida = LocalDateTime.of(2026, 3, 3, 8, 0);
        Entrega parcial = new Entrega("outroId", "outroPedido", "novoMotorista", null, " ", "Olinda", null,
                saida, null, StatusEntrega.EM_TRANSITO, "Nova obs", null, null);

        EntregaDocument atualizado = document.atualizar(parcial);

        assertThat(atualizado.id()).isEqualTo(ID);
        assertThat(atualizado.pedidoId()).isEqualTo(PEDIDO_ID);
        assertThat(atualizado.motoristaId()).isEqualTo("novoMotorista");
        assertThat(atualizado.veiculoId()).isEqualTo(VEICULO_ID);
        assertThat(atualizado.enderecoEntrega()).isEqualTo(ENDERECO);
        assertThat(atualizado.cidade()).isEqualTo("Olinda");
        assertThat(atualizado.estado()).isEqualTo(ESTADO);
        assertThat(atualizado.dataSaida()).isEqualTo(saida);
        assertThat(atualizado.dataEntrega()).isNull();
        assertThat(atualizado.status()).isEqualTo(StatusEntrega.EM_TRANSITO);
        assertThat(atualizado.observacao()).isEqualTo("Nova obs");
        assertThat(atualizado.dataCriacao()).isEqualTo(DATA);
        assertThat(atualizado.dataAtualizacao()).isEqualTo(DATA);
    }

    @Test
    void atualizarSemObservacaoDeveManterAtual() {
        EntregaDocument document = EntregaDocument.fromDomain(entregaSalva());
        Entrega vazia = new Entrega(null, null, null, null, null, null, null, null, null, null, null, null, null);

        assertThat(document.atualizar(vazia)).isEqualTo(document);
    }
}
