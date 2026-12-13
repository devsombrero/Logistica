package br.com.devsombrero.logistica.adapter.out.persistence.entrega;

import br.com.devsombrero.logistica.application.port.out.entrega.EntregaPersistenceOutputPort;
import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.logistica.domain.model.Entrega;
import br.com.devsombrero.logistica.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EntregaPersistenceAdapter implements EntregaPersistenceOutputPort {
    private static final int TAMANHO_PAGINA_PADRAO = 20;
    private static final Sort ORDENACAO_PADRAO = Sort.by(Sort.Direction.DESC, "dataCriacao");

    private final EntregaMongoRepository entregaMongoRepository;

    @Override
    public boolean existePorPedido(String pedidoId) {
        return entregaMongoRepository.existsByPedidoId(pedidoId);
    }

    @Override
    public Optional<Entrega> buscarPorPedido(String pedidoId) {
        return entregaMongoRepository.findByPedidoId(pedidoId)
                .map(EntregaDocument::toDomain);
    }

    @Override
    public Paginado<Entrega> buscarEntregasPorMotorista(String motoristaId, int tamanhoPagina, int paginaAtual) {
        return toPaginado(entregaMongoRepository.findByMotoristaId(
                motoristaId,
                criarPageable(tamanhoPagina, paginaAtual)
        ));
    }

    @Override
    public Paginado<Entrega> buscarEntregasPorStatus(StatusEntrega status, int tamanhoPagina, int paginaAtual) {
        return toPaginado(entregaMongoRepository.findByStatus(
                status,
                criarPageable(tamanhoPagina, paginaAtual)
        ));
    }

    @Override
    public Paginado<Entrega> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return toPaginado(entregaMongoRepository.findAll(criarPageable(tamanhoPagina, paginaAtual)));
    }

    @Override
    public Optional<Entrega> buscarPorId(String id) {
        return entregaMongoRepository.findById(id)
                .map(EntregaDocument::toDomain);
    }

    @Override
    public Entrega salvar(Entrega entidade) {
        EntregaDocument salvo = entregaMongoRepository.save(EntregaDocument.fromDomain(entidade));
        return EntregaDocument.toDomain(salvo);
    }

    @Override
    public Entrega atualizar(String id, Entrega entidade) {
        EntregaDocument atual = entregaMongoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException(
                        "Entrega " + id + " não encontrada"));

        EntregaDocument atualizado = entregaMongoRepository.save(atual.atualizar(entidade));
        return EntregaDocument.toDomain(atualizado);
    }

    @Override
    public void deletar(String id) {
        if (!entregaMongoRepository.existsById(id)) {
            throw new EntidadeNotFoundException("Entrega " + id + " não encontrada");
        }
        entregaMongoRepository.deleteById(id);
    }

    private Pageable criarPageable(int tamanhoPagina, int paginaAtual) {
        int pagina = Math.max(paginaAtual, 0);
        int tamanho = tamanhoPagina > 0 ? tamanhoPagina : TAMANHO_PAGINA_PADRAO;
        return PageRequest.of(pagina, tamanho, ORDENACAO_PADRAO);
    }

    private Paginado<Entrega> toPaginado(Page<EntregaDocument> pagina) {
        return new Paginado<>(
                pagina.getContent().stream()
                        .map(EntregaDocument::toDomain)
                        .toList(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalPages(),
                pagina.getTotalElements()
        );
    }
}
