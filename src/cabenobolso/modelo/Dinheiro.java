package cabenobolso.modelo;

import java.math.BigDecimal;

// Os valores ficam guardados em centavos (long) pra não ter problema de arredondamento com double.
// Essa classe só converte de texto pra centavos e de centavos pra texto.
public final class Dinheiro {

    private Dinheiro() {
    }

    public static long paraCentavos(String texto, String nomeCampo) throws RegraNegocioException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new RegraNegocioException("O campo " + nomeCampo + " é obrigatório.");
        }
        String limpo = texto.trim().replace("R$", "").replace(" ", "");
        // aceita 1.234,56 e 1234.56
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            BigDecimal valor = new BigDecimal(limpo);
            if (valor.scale() > 2) {
                throw new RegraNegocioException("O campo " + nomeCampo + " aceita no máximo 2 casas decimais.");
            }
            return valor.movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new RegraNegocioException("Valor inválido no campo " + nomeCampo + ": " + texto);
        }
    }

    public static String formatar(long centavos) {
        String sinal = centavos < 0 ? "-" : "";
        long abs = Math.abs(centavos);
        return sinal + "R$ " + (abs / 100) + "," + String.format("%02d", abs % 100);
    }

    // sem o "R$", usado pra preencher os campos de texto na tela
    public static String paraTexto(long centavos) {
        return (centavos / 100) + "," + String.format("%02d", centavos % 100);
    }
}
