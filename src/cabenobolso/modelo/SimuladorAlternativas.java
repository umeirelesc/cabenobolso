package cabenobolso.modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Objetivo extra: procura quais despesas opcionais manter para que ninguém passe do orçamento,
 * buscando a maior soma de prioridades.
 *
 * Como são no máximo 10 opcionais, dá pra testar todas as combinações (2^10 = 1024).
 * Cada combinação é representada por um número (máscara de bits): o bit i ligado = opcional i mantida.
 * As essenciais entram sempre. Se só as essenciais já estouram o orçamento de alguém, não existe solução.
 */
public class SimuladorAlternativas {

    public static final int MAX_OPCIONAIS = 10;

    public ResultadoSimulacao simular(Planejamento planejamento) throws RegraNegocioException {
        List<Participante> pessoas = planejamento.getParticipantes();
        List<Despesa> essenciais = new ArrayList<>();
        List<Despesa> opcionais = new ArrayList<>();

        for (Despesa d : planejamento.getDespesas()) {
            if (d.isEssencial()) {
                essenciais.add(d);
            } else {
                opcionais.add(d);
            }
        }
        if (opcionais.size() > MAX_OPCIONAIS) {
            throw new RegraNegocioException("O simulador aceita no máximo " + MAX_OPCIONAIS + " despesas opcionais.");
        }

        // custo de cada pessoa só com as essenciais
        Map<Participante, Long> base = new HashMap<>();
        for (Participante p : pessoas) {
            long soma = 0;
            for (Despesa d : essenciais) {
                soma += d.valorDe(p);
            }
            base.put(p, soma);
        }

        // se as essenciais não cabem, para aqui
        List<String> estouros = new ArrayList<>();
        for (Participante p : pessoas) {
            long excesso = base.get(p) - p.getOrcamento();
            if (excesso > 0) {
                estouros.add(p.getNome() + ": as despesas essenciais custam " + Dinheiro.formatar(base.get(p))
                        + " e o orçamento é " + Dinheiro.formatar(p.getOrcamento())
                        + " (excesso de " + Dinheiro.formatar(excesso) + ")");
            }
        }
        if (!estouros.isEmpty()) {
            ResultadoSimulacao semSolucao = new ResultadoSimulacao(false);
            for (String s : estouros) {
                semSolucao.adicionarProblema(s);
            }
            for (Participante p : pessoas) {
                semSolucao.definirTotal(p, base.get(p));
            }
            return semSolucao;
        }

        // testa todas as combinações de opcionais
        int melhorMascara = -1;
        int melhorPrioridade = -1;
        int combinacoes = 1 << opcionais.size();

        for (int mascara = 0; mascara < combinacoes; mascara++) {
            boolean cabe = true;
            for (Participante p : pessoas) {
                long total = base.get(p);
                for (int i = 0; i < opcionais.size(); i++) {
                    if ((mascara & (1 << i)) != 0) {
                        total += opcionais.get(i).valorDe(p);
                    }
                }
                if (total > p.getOrcamento()) {
                    cabe = false;
                    break;
                }
            }
            if (!cabe) {
                continue;
            }
            int prioridade = 0;
            for (int i = 0; i < opcionais.size(); i++) {
                if ((mascara & (1 << i)) != 0) {
                    prioridade += opcionais.get(i).getPrioridade();
                }
            }
            // em caso de empate fica a primeira encontrada (o enunciado aceita qualquer empate)
            if (prioridade > melhorPrioridade) {
                melhorPrioridade = prioridade;
                melhorMascara = mascara;
            }
        }

        // a máscara 0 (só essenciais) sempre cabe aqui, então melhorMascara nunca fica -1
        ResultadoSimulacao resultado = new ResultadoSimulacao(true);
        resultado.setSomaPrioridades(melhorPrioridade);
        for (Despesa d : essenciais) {
            resultado.adicionarMantida(d);
        }
        for (int i = 0; i < opcionais.size(); i++) {
            if ((melhorMascara & (1 << i)) != 0) {
                resultado.adicionarMantida(opcionais.get(i));
            } else {
                resultado.adicionarRetirada(opcionais.get(i));
            }
        }
        for (Participante p : pessoas) {
            long total = 0;
            for (Despesa d : resultado.getMantidas()) {
                total += d.valorDe(p);
            }
            resultado.definirTotal(p, total);
        }
        return resultado;
    }
}
