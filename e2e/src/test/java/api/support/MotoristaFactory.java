package api.support;

import api.model.Motorista;

import java.time.LocalDate;

public final class MotoristaFactory {

    private MotoristaFactory() {}

    public static Motorista comStatus(String status) {
        return new Motorista(
                "Motorista E2E",
                Dados.digitos(11),
                "819" + Dados.digitos(8),
                Dados.digitos(11),
                LocalDate.now().plusYears(3).toString(),
                status);
    }

    public static Motorista valido() {
        return comStatus("ATIVO");
    }

    public static Motorista comCpf(String cpf) {
        Motorista base = valido();
        return new Motorista(base.nome(), cpf, base.telefone(), base.cnh(),
                base.validadeCnh(), base.status());
    }

    public static Motorista comValidadeCnh(String validade) {
        Motorista base = valido();
        return new Motorista(base.nome(), base.cpf(), base.telefone(), base.cnh(),
                validade, base.status());
    }
}
