package cabenobolso.modelo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Valor fixo dividido entre os participantes selecionados.
// Se a divisão não for exata, os centavos que sobram vão um pra cada, pela ordem crescente do código.
public class DespesaFixa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaFixa(String descricao, long valor, List<Participante> participantes) throws RegraNegocioException {
        super(descricao, valor, participantes);
    }

    @Override
    public Map<Integer, Long> calcularRateio() {
        Map<Integer, Long> rateio = new LinkedHashMap<>();
        List<Participante> lista = getParticipantes(); // já vem ordenada pelo código
        long parte = getValor() / lista.size();
        long resto = getValor() % lista.size();

        for (Participante p : lista) {
            long valorDaPessoa = parte;
            if (resto > 0) {
                valorDaPessoa++;
                resto--;
            }
            rateio.put(p.getCodigo(), valorDaPessoa);
        }
        return rateio;
    }

    @Override
    public String getTipo() {
        return "Fixa";
    }
}
