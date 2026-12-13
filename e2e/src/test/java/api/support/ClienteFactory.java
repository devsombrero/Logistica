package api.support;

import api.model.Cliente;

public final class ClienteFactory {

    private ClienteFactory() {}

    public static Cliente valido() {
        String codigo = Dados.digitos(11);
        return new Cliente(
                "Cliente E2E " + codigo,
                codigo,
                "819" + Dados.digitos(8),
                "e2e." + codigo + "@email.com",
                "Rua dos Testes, " + Dados.digitos(3),
                "Recife",
                "PE");
    }

    public static Cliente comEmail(String email) {
        Cliente base = valido();
        return new Cliente(base.nome(), base.documento(), base.telefone(), email,
                base.endereco(), base.cidade(), base.estado());
    }
}
