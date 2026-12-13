package api.support;

import api.model.Produto;

import java.math.BigDecimal;

public final class ProdutoFactory {

    private ProdutoFactory() {}

    public static Produto comValor(BigDecimal valor) {
        return new Produto(
                "E2E-" + Dados.letras(4) + "-" + Dados.digitos(6),
                "Produto E2E",
                "Produto criado pelos testes de API",
                new BigDecimal("1.50"),
                new BigDecimal("20"),
                new BigDecimal("25"),
                new BigDecimal("30"),
                valor);
    }

    public static Produto valido() {
        return comValor(new BigDecimal("99.90"));
    }

    public static Produto comSku(String sku) {
        Produto base = valido();
        return new Produto(sku, base.nome(), base.descricao(), base.peso(),
                base.altura(), base.largura(), base.comprimento(), base.valor());
    }
}
