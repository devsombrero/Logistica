package api.support;

import api.model.Veiculo;

import java.math.BigDecimal;

public final class VeiculoFactory {

    private VeiculoFactory() {}

    public static Veiculo comStatus(String status) {
        return new Veiculo(Dados.placa(), "Accelo", "Mercedes-Benz",
                new BigDecimal("4000"), status);
    }

    public static Veiculo valido() {
        return comStatus("DISPONIVEL");
    }

    public static Veiculo comPlaca(String placa) {
        Veiculo base = valido();
        return new Veiculo(placa, base.modelo(), base.marca(), base.capacidadeCarga(), base.status());
    }
}
