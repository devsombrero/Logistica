package br.com.devsombrero.logistica.adapter.out.persistence.entrega;

import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EntregaMongoRepository extends MongoRepository<EntregaDocument, String> {
    boolean existsByPedidoId(String pedidoId);

    Optional<EntregaDocument> findByPedidoId(String pedidoId);

    Page<EntregaDocument> findByMotoristaId(String motoristaId, Pageable pageable);

    Page<EntregaDocument> findByStatus(StatusEntrega status, Pageable pageable);
}
