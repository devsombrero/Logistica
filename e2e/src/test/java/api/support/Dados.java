package api.support;

import java.util.concurrent.ThreadLocalRandom;

public final class Dados {

    private static final String LETRAS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private Dados() {}

    public static String digitos(int quantidade) {
        StringBuilder sb = new StringBuilder();
        sb.append(ThreadLocalRandom.current().nextInt(1, 10));
        for (int i = 1; i < quantidade; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(10));
        }
        return sb.toString();
    }

    public static String letras(int quantidade) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < quantidade; i++) {
            sb.append(LETRAS.charAt(ThreadLocalRandom.current().nextInt(LETRAS.length())));
        }
        return sb.toString();
    }

    public static String placa() {
        return letras(3) + digitos(1) + letras(1) + digitos(2);
    }
}
