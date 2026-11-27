package cabenobolso.modelo;

import java.util.Arrays;
import java.util.List;

/*
 * Cenário da equipe: jantar de encerramento do semestre no restaurante Esttaleiro
 * (Cais do Porto, Fortaleza). Os participantes são os integrantes da equipe.
 * Os valores são fictícios, estimados a partir do preço do menu de jantar divulgado
 * pelo restaurante (R$ 115,00 com entrada, prato e sobremesa) e de corridas de Uber na cidade.
 */
public final class CenarioEquipe {

    private CenarioEquipe() {
    }

    public static Planejamento criar() {
        try {
            Planejamento p = new Planejamento("Jantar de fim de semestre no Esttaleiro");
            p.cadastrarParticipante(1, "Matheus", 20000);
            p.cadastrarParticipante(2, "Felipe", 22000);
            p.cadastrarParticipante(3, "Cibely", 18000);
            p.cadastrarParticipante(4, "José Airton", 19000);
            p.cadastrarParticipante(5, "Daniel", 18000);

            Participante matheus = p.buscarParticipante(1);
            Participante felipe = p.buscarParticipante(2);
            Participante cibely = p.buscarParticipante(3);
            Participante jose = p.buscarParticipante(4);
            Participante daniel = p.buscarParticipante(5);
            List<Participante> todos = Arrays.asList(matheus, felipe, cibely, jose, daniel);

            // na ida o grupo foi em dois carros (cada um divide só o seu)
            // R$ 27,80 / 3 não é exato: os 2 centavos que sobram vão para os códigos 1 e 2
            p.adicionarDespesa(new DespesaFixa("Uber ida (carro 1)", 2780, Arrays.asList(matheus, felipe, cibely)));
            p.adicionarDespesa(new DespesaFixa("Uber ida (carro 2)", 3140, Arrays.asList(jose, daniel)));
            p.adicionarDespesa(new DespesaPorPessoa("Menu jantar", 11500, todos));
            p.adicionarDespesa(new DespesaPorPessoa("Refri ou suco", 1200, todos));
            p.adicionarDespesa(new DespesaPorPessoa("Aperol Spritz", 4200, Arrays.asList(felipe, cibely, jose)));
            // R$ 58,00 / 3: sobra 1 centavo, que vai para o código 1
            p.adicionarDespesa(new DespesaFixa("Tacos de atum", 5800, Arrays.asList(matheus, felipe, daniel)));
            // na volta, um UberXL para os cinco
            p.adicionarDespesa(new DespesaFixa("Uber volta (XL)", 6490, todos));

            // "Menu jantar" = entrada, prato principal e sobremesa (R$ 115,00 por pessoa)
            // classificação usada no simulador
            p.getDespesa(4).marcarOpcional(2); // drink
            p.getDespesa(5).marcarOpcional(1); // porção extra
            return p;
        } catch (RegraNegocioException e) {
            throw new IllegalStateException("Erro ao montar o cenário da equipe: " + e.getMessage());
        }
    }
}
