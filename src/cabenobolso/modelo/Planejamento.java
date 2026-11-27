package cabenobolso.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Planejamento implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    // TreeMap: a chave é o código, então não deixa repetir e já fica em ordem crescente
    private Map<Integer, Participante> participantes = new TreeMap<>();
    // ArrayList: mantém a ordem em que as despesas foram cadastradas e dá acesso pelo índice da tabela
    private List<Despesa> despesas = new ArrayList<>();

    public Planejamento(String nome) {
        setNome(nome);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = (nome == null || nome.trim().isEmpty()) ? "Novo planejamento" : nome.trim();
    }

    // ---------- participantes ----------

    public void cadastrarParticipante(int codigo, String nome, long orcamento) throws RegraNegocioException {
        if (participantes.containsKey(codigo)) {
            throw new RegraNegocioException("Já existe um participante com o código " + codigo + ".");
        }
        Participante p = new Participante(codigo, nome, orcamento);
        participantes.put(codigo, p);
    }

    public void alterarParticipante(int codigo, String novoNome, long novoOrcamento) throws RegraNegocioException {
        Participante p = buscarParticipante(codigo);
        // valida os dois antes de mudar qualquer coisa, pra não ficar meio alterado
        Participante.validarNome(novoNome);
        Participante.validarOrcamento(novoOrcamento);
        p.setNome(novoNome);
        p.setOrcamento(novoOrcamento);
    }

    public void excluirParticipante(int codigo) throws RegraNegocioException {
        Participante p = buscarParticipante(codigo);
        for (Despesa d : despesas) {
            if (d.envolve(p)) {
                throw new RegraNegocioException("Não é possível excluir " + p.getNome()
                        + ", pois este participante está na despesa \"" + d.getDescricao()
                        + "\". Exclua a despesa ou desmarque o participante nela antes.");
            }
        }
        participantes.remove(codigo);
    }

    public Participante buscarParticipante(int codigo) throws RegraNegocioException {
        Participante p = participantes.get(codigo);
        if (p == null) {
            throw new RegraNegocioException("Participante com código " + codigo + " não encontrado.");
        }
        return p;
    }

    public List<Participante> getParticipantes() {
        return Collections.unmodifiableList(new ArrayList<>(participantes.values()));
    }

    // ---------- despesas ----------

    public void adicionarDespesa(Despesa despesa) throws RegraNegocioException {
        verificarParticipantesDaDespesa(despesa);
        despesas.add(despesa);
    }

    public void substituirDespesa(int indice, Despesa nova) throws RegraNegocioException {
        verificarIndice(indice);
        verificarParticipantesDaDespesa(nova);
        nova.copiarClassificacaoDe(despesas.get(indice));
        despesas.set(indice, nova);
    }

    public void removerDespesa(int indice) throws RegraNegocioException {
        verificarIndice(indice);
        despesas.remove(indice);
    }

    public Despesa getDespesa(int indice) throws RegraNegocioException {
        verificarIndice(indice);
        return despesas.get(indice);
    }

    public List<Despesa> getDespesas() {
        return Collections.unmodifiableList(despesas);
    }

    private void verificarIndice(int indice) throws RegraNegocioException {
        if (indice < 0 || indice >= despesas.size()) {
            throw new RegraNegocioException("Selecione uma despesa válida.");
        }
    }

    // a despesa só pode ter participantes que estão cadastrados NESTE planejamento
    private void verificarParticipantesDaDespesa(Despesa d) throws RegraNegocioException {
        for (Participante p : d.getParticipantes()) {
            if (participantes.get(p.getCodigo()) != p) {
                throw new RegraNegocioException("O participante " + p + " não está cadastrado no planejamento.");
            }
        }
    }

    // ---------- cálculos ----------

    public long totalDoParticipante(Participante p) {
        long total = 0;
        for (Despesa d : despesas) {
            total += d.valorDe(p); // polimorfismo: cada despesa calcula do seu jeito
        }
        return total;
    }

    public long custoTotal() {
        long total = 0;
        for (Despesa d : despesas) {
            total += d.getCustoTotal();
        }
        return total;
    }

    // quanto passou do orçamento (0 se estiver dentro)
    public long valorExcedido(Participante p) {
        long diferenca = totalDoParticipante(p) - p.getOrcamento();
        return diferenca > 0 ? diferenca : 0;
    }

    public boolean dentroDoOrcamento(Participante p) {
        return totalDoParticipante(p) <= p.getOrcamento();
    }

    public String situacao(Participante p) {
        long excedido = valorExcedido(p);
        if (excedido == 0) {
            return "Dentro do orçamento";
        }
        return "Excede em " + Dinheiro.formatar(excedido);
    }
}
