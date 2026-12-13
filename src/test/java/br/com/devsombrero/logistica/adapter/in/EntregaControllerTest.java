package br.com.devsombrero.logistica.adapter.in;

import br.com.devsombrero.logistica.adapter.in.rest.entrega.EntregaController;
import br.com.devsombrero.logistica.domain.dto.RetornoEntrega;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import br.com.devsombrero.logistica.domain.service.EntregaService;
import br.com.devsombrero.logistica.support.EntregaFixture;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static br.com.devsombrero.logistica.support.EntregaFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EntregaController.class)
class EntregaControllerTest {

    private static final String URL = "/v1/entregas";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntregaService entregaService;

    private final RetornoEntrega retorno = EntregaFixture.retornoEntrega();
    private final Paginado<RetornoEntrega> paginado = new Paginado<>(List.of(retorno), 0, 20, 1, 1L);

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(entregaService.cadastrar(any())).thenReturn(retorno);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pedidoId": "%s", "motoristaId": "%s", "veiculoId": "%s",
                                 "enderecoEntrega": "%s", "cidade": "%s", "estado": "%s", "observacao": "%s"}
                                """.formatted(PEDIDO_ID, MOTORISTA_ID, VEICULO_ID, ENDERECO, CIDADE, ESTADO, OBSERVACAO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.status").value("AGUARDANDO"));

        ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
        verify(entregaService).cadastrar(captor.capture());
        assertThat(captor.getValue()).isEqualTo(requisicaoCadastro());
    }

    @Test
    void cadastrarComCamposInvalidosDeveRetornar400() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pedidoId\": \"\", \"motoristaId\": \"\", \"veiculoId\": \"\", \"estado\": \"PER\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(entregaService);
    }

    @Test
    void buscarPorIdDeveRetornar200() throws Exception {
        when(entregaService.buscarPorId(ID)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pedidoId").value(PEDIDO_ID));
    }

    @Test
    void buscarPorIdInexistenteDeveRetornar404() throws Exception {
        when(entregaService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Entrega x não encontrada"));

        mockMvc.perform(get(URL + "/x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Entrega x não encontrada"));
    }

    @Test
    void buscarPorPedidoDeveRetornar200() throws Exception {
        when(entregaService.buscarPorPedido(PEDIDO_ID)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/pedido/" + PEDIDO_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void buscasPaginadasDevemRetornar200() throws Exception {
        when(entregaService.buscarPaginado(20, 0)).thenReturn(paginado);
        when(entregaService.buscarPorMotorista(MOTORISTA_ID, 5, 1)).thenReturn(paginado);
        when(entregaService.buscarPorStatus(StatusEntrega.EM_TRANSITO, 20, 0)).thenReturn(paginado);

        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.conteudo[0].id").value(ID));
        mockMvc.perform(get(URL + "/motorista/" + MOTORISTA_ID).param("tamanhoPagina", "5").param("paginaAtual", "1"))
                .andExpect(status().isOk());
        mockMvc.perform(get(URL + "/status/EM_TRANSITO")).andExpect(status().isOk());
    }

    @Test
    void atualizarDeveRetornar200() throws Exception {
        when(entregaService.atualizar(eq(ID), any())).thenReturn(retorno);

        mockMvc.perform(patch(URL + "/" + ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motoristaId\": \"%s\", \"observacao\": \"%s\"}".formatted(MOTORISTA_ID, OBSERVACAO)))
                .andExpect(status().isOk());

        ArgumentCaptor<Entrega> captor = ArgumentCaptor.forClass(Entrega.class);
        verify(entregaService).atualizar(eq(ID), captor.capture());
        assertThat(captor.getValue()).isEqualTo(requisicaoAtualizacao(MOTORISTA_ID, null));
    }

    @Test
    void transicoesDeStatusDevemRetornar200() throws Exception {
        when(entregaService.iniciar(ID)).thenReturn(retorno);
        when(entregaService.concluir(ID)).thenReturn(retorno);
        when(entregaService.cancelar(ID)).thenReturn(retorno);

        mockMvc.perform(patch(URL + "/" + ID + "/iniciar")).andExpect(status().isOk());
        mockMvc.perform(patch(URL + "/" + ID + "/concluir")).andExpect(status().isOk());
        mockMvc.perform(patch(URL + "/" + ID + "/cancelar")).andExpect(status().isOk());

        verify(entregaService).iniciar(ID);
        verify(entregaService).concluir(ID);
        verify(entregaService).cancelar(ID);
    }
}
