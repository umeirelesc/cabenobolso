package cabenobolso.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Resultado do simulador. Não mexe no planejamento, só guarda a sugestão.
public class ResultadoSimulacao {

    private final boolean temSolucao;
    private final List<Despesa> mantidas = new ArrayList<>();
    private final List<Despesa> retiradas = new ArrayList<>();
    private final Map<Participante, Long> totais = new LinkedHashMap<>();
    private final List<String> problemas = new ArrayList<>();
    private int somaPrioridades;

    ResultadoSimulacao(boolean temSolucao) {
        this.temSolucao = temSolucao;
    }

    void adicionarMantida(Despesa d) {
        mantidas.add(d);
    }

    void adicionarRetirada(Despesa d) {
        retiradas.add(d);
    }

    void definirTotal(Participante p, long total) {
        totais.put(p, total);
    }

    void adicionarProblema(String problema) {
        problemas.add(problema);
    }

    void setSomaPrioridades(int soma) {
        this.somaPrioridades = soma;
    }

    public boolean temSolucao() {
        return temSolucao;
    }

    public List<Despesa> getMantidas() {
        return mantidas;
    }

    public List<Despesa> getRetiradas() {
        return retiradas;
    }

    public Map<Participante, Long> getTotais() {
        return totais;
    }

    public long getTotalDe(Participante p) {
        Long v = totais.get(p);
        return v == null ? 0 : v;
    }

    public long getCustoTotal() {
        long soma = 0;
        for (long v : totais.values()) {
            soma += v;
        }
        return soma;
    }

    public List<String> getProblemas() {
        return problemas;
    }

    public int getSomaPrioridades() {
        return somaPrioridades;
    }
}
