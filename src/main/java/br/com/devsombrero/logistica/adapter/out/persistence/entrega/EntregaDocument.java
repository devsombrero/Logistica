package br.com.devsombrero.logistica.adapter.out.persistence.entrega;

import br.com.devsombrero.logistica.domain.enumerator.StatusEntrega;
import br.com.devsombrero.logistica.domain.model.Entrega;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

import static br.com.devsombrero.logistica.utils.PersistenceUtils.valorOuAtual;

@Document("entregas")
public record EntregaDocument(
        @Id
        String id,
        @Indexed(unique = true)
        String pedidoId,
        @Indexed
        String motoristaId,
        String veiculoId,
        String enderecoEntrega,
        String cidade,
        String estado,
        LocalDateTime dataSaida,
        LocalDateTime dataEntrega,
        @Indexed
        StatusEntrega status,
        String observacao,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static EntregaDocument fromDomain(Entrega entrega) {
        return new EntregaDocument(
                entrega.id(),
                entrega.pedidoId(),
                entrega.motoristaId(),
                entrega.veiculoId(),
                entrega.enderecoEntrega(),
                entrega.cidade(),
                entrega.estado(),
                entrega.dataSaida(),
                entrega.dataEntrega(),
                entrega.status(),
                entrega.observacao(),
                entrega.dataCriacao(),
                entrega.dataAtualizacao()
        );
    }

    public static Entrega toDomain(EntregaDocument document) {
        return new Entrega(
                document.id(),
                document.pedidoId(),
                document.motoristaId(),
                document.veiculoId(),
                document.enderecoEntrega(),
                document.cidade(),
                document.estado(),
                document.dataSaida(),
                document.dataEntrega(),
                document.status(),
                document.observacao(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public EntregaDocument atualizar(Entrega entrega) {
        return new EntregaDocument(
                this.id,
                this.pedidoId,
                valorOuAtual(this.motoristaId, entrega.motoristaId()),
                valorOuAtual(this.veiculoId, entrega.veiculoId()),
                valorOuAtual(this.enderecoEntrega, entrega.enderecoEntrega()),
                valorOuAtual(this.cidade, entrega.cidade()),
                valorOuAtual(this.estado, entrega.estado()),
                valorOuAtual(this.dataSaida, entrega.dataSaida()),
                valorOuAtual(this.dataEntrega, entrega.dataEntrega()),
                valorOuAtual(this.status, entrega.status()),
                entrega.observacao() != null ? entrega.observacao() : this.observacao,
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
