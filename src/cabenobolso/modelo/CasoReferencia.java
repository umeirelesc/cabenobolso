package cabenobolso.modelo;

import java.util.Arrays;

// Monta o passeio da turma da seção 4 do enunciado. Usado no menu "Carregar caso de referência" e nos testes.
public final class CasoReferencia {

    private CasoReferencia() {
    }

    public static Planejamento criar() {
        try {
            Planejamento p = new Planejamento("Passeio da turma");
            p.cadastrarParticipante(1, "Ana", 7000);
            p.cadastrarParticipante(2, "Bruno", 6000);
            p.cadastrarParticipante(3, "Carla", 7000);

            Participante ana = p.buscarParticipante(1);
            Participante bruno = p.buscarParticipante(2);
            Participante carla = p.buscarParticipante(3);

            p.adicionarDespesa(new DespesaFixa("Transporte", 9000, Arrays.asList(ana, bruno, carla)));
            p.adicionarDespesa(new DespesaPorPessoa("Almoço", 2000, Arrays.asList(ana, bruno, carla)));
            p.adicionarDespesa(new DespesaFixa("Atividade recreativa", 3000, Arrays.asList(ana, carla)));
            p.adicionarDespesa(new DespesaPorPessoa("Sobremesa", 1000, Arrays.asList(ana, bruno, carla)));
            return p;
        } catch (RegraNegocioException e) {
            // não deveria acontecer, os dados são fixos
            throw new IllegalStateException("Erro ao montar o caso de referência: " + e.getMessage());
        }
    }

    // mesma coisa, mas com a classificação do simulador (seção 7)
    public static Planejamento criarComClassificacao() {
        Planejamento p = criar();
        try {
            p.getDespesa(2).marcarOpcional(3); // atividade recreativa
            p.getDespesa(3).marcarOpcional(1); // sobremesa
        } catch (RegraNegocioException e) {
            throw new IllegalStateException(e.getMessage());
        }
        return p;
    }
}
