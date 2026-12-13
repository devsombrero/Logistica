package br.com.devsombrero.logistica.domain.model;

import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.logistica.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.logistica.support.EntregaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EntregaTest {

    @Test
    void criarNovaDeveIniciarAguardandoSemDatas() {
        Entrega entrega = Entrega.criarNova(PEDIDO_ID, MOTORISTA_ID, VEICULO_ID, ENDERECO, CIDADE, ESTADO, OBSERVACAO);

        assertThat(entrega.id()).isNull();
        assertThat(entrega.status()).isEqualTo(StatusEntrega.AGUARDANDO);
        assertThat(entrega.dataSaida()).isNull();
        assertThat(entrega.dataEntrega()).isNull();
        assertThat(entrega.pedidoId()).isEqualTo(PEDIDO_ID);
        assertThat(entrega.enderecoEntrega()).isEqualTo(ENDERECO);
        assertThat(entrega.observacao()).isEqualTo(OBSERVACAO);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void criarNovaDeveExigirEndereco(String valor) {
        assertThatThrownBy(() -> Entrega.criarNova(PEDIDO_ID, MOTORISTA_ID, VEICULO_ID, valor, CIDADE, ESTADO, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O endereço de entrega é obrigatório");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void criarNovaDeveExigirCidade(String valor) {
        assertThatThrownBy(() -> Entrega.criarNova(PEDIDO_ID, MOTORISTA_ID, VEICULO_ID, ENDERECO, valor, ESTADO, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("A cidade da entrega é obrigatória");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void criarNovaDeveExigirEstado(String valor) {
        assertThatThrownBy(() -> Entrega.criarNova(PEDIDO_ID, MOTORISTA_ID, VEICULO_ID, ENDERECO, CIDADE, valor, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("O estado da entrega é obrigatório");
    }

    @Test
    void predicadosDevemRefletirStatus() {
        assertThat(entrega(StatusEntrega.AGUARDANDO).podeSerCancelada()).isTrue();
        assertThat(entrega(StatusEntrega.EM_TRANSITO).podeSerCancelada()).isTrue();
        assertThat(entrega(StatusEntrega.ENTREGUE).podeSerCancelada()).isFalse();
        assertThat(entrega(StatusEntrega.CANCELADA).estaCancelada()).isTrue();
        assertThat(entrega(StatusEntrega.EM_TRANSITO).estaEmTransito()).isTrue();
        assertThat(entrega(StatusEntrega.AGUARDANDO).estaAguardando()).isTrue();
    }

    @Test
    void atualizarDeveSubstituirApenasCamposInformados() {
        Entrega atualizada = entregaSalva().atualizar("novoMotorista", null, " ", "Olinda", null, "Nova obs");

        assertThat(atualizada.motoristaId()).isEqualTo("novoMotorista");
        assertThat(atualizada.veiculoId()).isEqualTo(VEICULO_ID);
        assertThat(atualizada.enderecoEntrega()).isEqualTo(ENDERECO);
        assertThat(atualizada.cidade()).isEqualTo("Olinda");
        assertThat(atualizada.estado()).isEqualTo(ESTADO);
        assertThat(atualizada.observacao()).isEqualTo("Nova obs");
        assertThat(atualizada.status()).isEqualTo(StatusEntrega.AGUARDANDO);
    }

    @Test
    void atualizarSemObservacaoDeveManterAtual() {
        Entrega atualizada = entregaSalva().atualizar(null, null, null, null, null, null);

        assertThat(atualizada).isEqualTo(entregaSalva());
    }

    @ParameterizedTest
    @EnumSource(value = StatusEntrega.class, names = "AGUARDANDO", mode = EnumSource.Mode.EXCLUDE)
    void atualizarForaDeAguardandoDeveLancar(StatusEntrega status) {
        assertThatThrownBy(() -> entrega(status).atualizar(null, null, null, null, null, "obs"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Entrega " + ID + " não pode ser editada no status " + status);
    }

    @Test
    void iniciarDevePassarParaEmTransitoComDataSaida() {
        Entrega emTransito = entregaSalva().iniciar();

        assertThat(emTransito.status()).isEqualTo(StatusEntrega.EM_TRANSITO);
        assertThat(emTransito.dataSaida()).isNotNull();
        assertThat(emTransito.dataEntrega()).isNull();
    }

    @ParameterizedTest
    @EnumSource(value = StatusEntrega.class, names = "AGUARDANDO", mode = EnumSource.Mode.EXCLUDE)
    void iniciarForaDeAguardandoDeveLancar(StatusEntrega status) {
        assertThatThrownBy(() -> entrega(status).iniciar())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Entrega " + ID + " não pode ser iniciada no status " + status);
    }

    @Test
    void concluirDevePassarParaEntregueComDataEntrega() {
        Entrega entregue = entrega(StatusEntrega.EM_TRANSITO).concluir();

        assertThat(entregue.status()).isEqualTo(StatusEntrega.ENTREGUE);
        assertThat(entregue.dataSaida()).isEqualTo(DATA);
        assertThat(entregue.dataEntrega()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(value = StatusEntrega.class, names = "EM_TRANSITO", mode = EnumSource.Mode.EXCLUDE)
    void concluirForaDeEmTransitoDeveLancar(StatusEntrega status) {
        assertThatThrownBy(() -> entrega(status).concluir())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Entrega " + ID + " não pode ser concluída no status " + status);
    }

    @ParameterizedTest
    @EnumSource(value = StatusEntrega.class, names = {"AGUARDANDO", "EM_TRANSITO"})
    void cancelarDevePassarParaCancelada(StatusEntrega status) {
        Entrega cancelada = entrega(status).cancelar();

        assertThat(cancelada.status()).isEqualTo(StatusEntrega.CANCELADA);
        assertThat(cancelada.dataSaida()).isEqualTo(entrega(status).dataSaida());
    }

    @Test
    void cancelarEntregaCanceladaDeveLancar() {
        assertThatThrownBy(() -> entrega(StatusEntrega.CANCELADA).cancelar())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Entrega " + ID + " já está cancelada");
    }

    @Test
    void cancelarEntregaEntregueDeveLancar() {
        assertThatThrownBy(() -> entrega(StatusEntrega.ENTREGUE).cancelar())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Entrega " + ID + " não pode ser cancelada no status ENTREGUE");
    }

    @Test
    void statusEntregaDeveConterValoresDoSeed() {
        assertThat(StatusEntrega.values()).containsExactly(
                StatusEntrega.AGUARDANDO,
                StatusEntrega.EM_TRANSITO,
                StatusEntrega.ENTREGUE,
                StatusEntrega.CANCELADA
        );
        assertThat(EntregaFixture.retornoEntrega().status()).isEqualTo(StatusEntrega.AGUARDANDO);
    }
}
