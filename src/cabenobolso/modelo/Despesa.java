package cabenobolso.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Classe base das despesas. Cada tipo (fixa ou por pessoa) calcula o rateio do seu jeito.
public abstract class Despesa implements Serializable {

    private static final long serialVersionUID = 1L;

    private String descricao;
    private long valor; // valor informado, em centavos
    private List<Participante> participantes;

    // usados só no simulador (objetivo extra)
    private boolean essencial = true;
    private int prioridade = 0;

    protected Despesa(String descricao, long valor, List<Participante> participantes) throws RegraNegocioException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new RegraNegocioException("A descrição da despesa é obrigatória.");
        }
        if (valor <= 0) {
            throw new RegraNegocioException("O valor da despesa deve ser maior que zero.");
        }
        if (participantes == null || participantes.isEmpty()) {
            throw new RegraNegocioException("Selecione pelo menos um participante para a despesa.");
        }
        Set<Integer> codigos = new HashSet<>();
        for (Participante p : participantes) {
            if (!codigos.add(p.getCodigo())) {
                throw new RegraNegocioException("O participante " + p.getNome() + " foi selecionado mais de uma vez.");
            }
        }
        this.descricao = descricao.trim();
        this.valor = valor;
        this.participantes = new ArrayList<>(participantes);
        // deixo ordenado pelo código porque o rateio dos centavos depende dessa ordem
        this.participantes.sort(Comparator.comparingInt(Participante::getCodigo));
    }

    // retorna código do participante -> valor que ele paga (em centavos)
    public abstract Map<Integer, Long> calcularRateio();

    public abstract String getTipo();

    public long valorDe(Participante p) {
        Long v = calcularRateio().get(p.getCodigo());
        return v == null ? 0 : v;
    }

    public long getCustoTotal() {
        long soma = 0;
        for (long v : calcularRateio().values()) {
            soma += v;
        }
        return soma;
    }

    public boolean envolve(Participante p) {
        for (Participante x : participantes) {
            if (x.getCodigo() == p.getCodigo()) {
                return true;
            }
        }
        return false;
    }

    public String getDescricao() {
        return descricao;
    }

    public long getValor() {
        return valor;
    }

    public List<Participante> getParticipantes() {
        return Collections.unmodifiableList(participantes);
    }

    public String getNomesParticipantes() {
        StringBuilder sb = new StringBuilder();
        for (Participante p : participantes) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(p.getNome());
        }
        return sb.toString();
    }

    public boolean isEssencial() {
        return essencial;
    }

    public int getPrioridade() {
        return prioridade;
    }

    public void marcarEssencial() {
        this.essencial = true;
        this.prioridade = 0;
    }

    public void marcarOpcional(int prioridade) throws RegraNegocioException {
        if (prioridade <= 0) {
            throw new RegraNegocioException("A prioridade de uma despesa opcional deve ser um inteiro positivo.");
        }
        this.essencial = false;
        this.prioridade = prioridade;
    }

    // quando a despesa é editada, a classificação do simulador continua a mesma
    void copiarClassificacaoDe(Despesa outra) {
        this.essencial = outra.essencial;
        this.prioridade = outra.prioridade;
    }

    @Override
    public String toString() {
        return descricao + " (" + getTipo() + ")";
    }
}
