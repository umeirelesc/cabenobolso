package cabenobolso.controle;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import cabenobolso.modelo.CasoReferencia;
import cabenobolso.modelo.CenarioEquipe;
import cabenobolso.modelo.Despesa;
import cabenobolso.modelo.DespesaFixa;
import cabenobolso.modelo.DespesaPorPessoa;
import cabenobolso.modelo.Dinheiro;
import cabenobolso.modelo.Participante;
import cabenobolso.modelo.Planejamento;
import cabenobolso.modelo.RegraNegocioException;
import cabenobolso.modelo.ResultadoSimulacao;
import cabenobolso.modelo.SimuladorAlternativas;
import cabenobolso.persistencia.Persistencia;
import cabenobolso.persistencia.PersistenciaException;

/*
 * Fica entre a tela e o modelo: recebe o que o usuário digitou (texto),
 * converte, chama o modelo e avisa as telas pra se atualizarem.
 * As regras (validação e cálculo) ficam no modelo.
 */
public class PlanejamentoController {

    public static final String TIPO_FIXA = "Fixa";
    public static final String TIPO_POR_PESSOA = "Por pessoa";

    private Planejamento planejamento;
    private final Persistencia persistencia;
    private final SimuladorAlternativas simulador = new SimuladorAlternativas();
    private final List<Runnable> ouvintes = new ArrayList<>();

    public PlanejamentoController(Planejamento planejamento, Persistencia persistencia) {
        this.planejamento = planejamento;
        this.persistencia = persistencia;
    }

    public Planejamento getPlanejamento() {
        return planejamento;
    }

    // as telas se registram aqui pra serem avisadas quando algo mudar
    public void adicionarOuvinte(Runnable ouvinte) {
        ouvintes.add(ouvinte);
    }

    private void avisarMudanca() {
        for (Runnable r : ouvintes) {
            r.run();
        }
    }

    // ---------- participantes ----------

    public void cadastrarParticipante(String codigoTexto, String nome, String orcamentoTexto) throws RegraNegocioException {
        int codigo = lerCodigo(codigoTexto);
        long orcamento = Dinheiro.paraCentavos(orcamentoTexto, "orçamento");
        planejamento.cadastrarParticipante(codigo, nome, orcamento);
        avisarMudanca();
    }

    public void alterarParticipante(int codigo, String nome, String orcamentoTexto) throws RegraNegocioException {
        long orcamento = Dinheiro.paraCentavos(orcamentoTexto, "orçamento");
        planejamento.alterarParticipante(codigo, nome, orcamento);
        avisarMudanca();
    }

    public void excluirParticipante(int codigo) throws RegraNegocioException {
        planejamento.excluirParticipante(codigo);
        avisarMudanca();
    }

    private int lerCodigo(String texto) throws RegraNegocioException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new RegraNegocioException("O código do participante é obrigatório.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("O código deve ser um número inteiro.");
        }
    }

    // ---------- despesas ----------

    // indiceEdicao = -1 cadastra uma nova; senão substitui a despesa daquele índice
    public void salvarDespesa(int indiceEdicao, String descricao, String valorTexto, String tipo,
            List<Integer> codigosParticipantes) throws RegraNegocioException {
        long valor = Dinheiro.paraCentavos(valorTexto, "valor");

        List<Participante> selecionados = new ArrayList<>();
        for (int codigo : codigosParticipantes) {
            selecionados.add(planejamento.buscarParticipante(codigo));
        }

        Despesa despesa;
        if (TIPO_FIXA.equals(tipo)) {
            despesa = new DespesaFixa(descricao, valor, selecionados);
        } else if (TIPO_POR_PESSOA.equals(tipo)) {
            despesa = new DespesaPorPessoa(descricao, valor, selecionados);
        } else {
            throw new RegraNegocioException("Escolha o tipo da despesa.");
        }

        if (indiceEdicao < 0) {
            planejamento.adicionarDespesa(despesa);
        } else {
            planejamento.substituirDespesa(indiceEdicao, despesa);
        }
        avisarMudanca();
    }

    public void excluirDespesa(int indice) throws RegraNegocioException {
        planejamento.removerDespesa(indice);
        avisarMudanca();
    }

    // ---------- simulador ----------

    public void classificarDespesa(int indice, boolean essencial, int prioridade) throws RegraNegocioException {
        Despesa d = planejamento.getDespesa(indice);
        if (essencial) {
            d.marcarEssencial();
        } else {
            d.marcarOpcional(prioridade);
        }
        avisarMudanca();
    }

    public ResultadoSimulacao simular() throws RegraNegocioException {
        return simulador.simular(planejamento);
    }

    // ---------- arquivo ----------

    public void novoPlanejamento(String nome) {
        planejamento = new Planejamento(nome);
        avisarMudanca();
    }

    public void carregarCasoReferencia() {
        planejamento = CasoReferencia.criarComClassificacao();
        avisarMudanca();
    }

    public void carregarCenarioEquipe() {
        planejamento = CenarioEquipe.criar();
        avisarMudanca();
    }

    public void salvar(File arquivo) throws PersistenciaException {
        persistencia.salvar(planejamento, arquivo);
    }

    public void carregar(File arquivo) throws PersistenciaException {
        // só troca o planejamento atual se a leitura deu certo
        Planejamento lido = persistencia.carregar(arquivo);
        planejamento = lido;
        avisarMudanca();
    }
}
