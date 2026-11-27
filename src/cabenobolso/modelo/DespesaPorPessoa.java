package cabenobolso.modelo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Cada participante selecionado paga o valor unitário inteiro (ex: ingresso, almoço).
public class DespesaPorPessoa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaPorPessoa(String descricao, long valorUnitario, List<Participante> participantes) throws RegraNegocioException {
        super(descricao, valorUnitario, participantes);
    }

    @Override
    public Map<Integer, Long> calcularRateio() {
        Map<Integer, Long> rateio = new LinkedHashMap<>();
        for (Participante p : getParticipantes()) {
            rateio.put(p.getCodigo(), getValor());
        }
        return rateio;
    }

    @Override
    public String getTipo() {
        return "Por pessoa";
    }
}
