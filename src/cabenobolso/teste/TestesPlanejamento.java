package cabenobolso.teste;

import java.io.File;
import java.io.FileWriter;
import java.util.Arrays;

import cabenobolso.controle.PlanejamentoController;
import cabenobolso.modelo.CasoReferencia;
import cabenobolso.modelo.CenarioEquipe;
import cabenobolso.modelo.Despesa;
import cabenobolso.modelo.DespesaFixa;
import cabenobolso.modelo.Dinheiro;
import cabenobolso.modelo.Participante;
import cabenobolso.modelo.Planejamento;
import cabenobolso.modelo.RegraNegocioException;
import cabenobolso.modelo.ResultadoSimulacao;
import cabenobolso.persistencia.ArquivoPersistencia;
import cabenobolso.persistencia.PersistenciaException;

/*
 * Testes dos cenários da seção 4 (e da seção 7) sem precisar abrir a tela.
 * Não usei JUnit pra não depender de biblioteca externa; é só rodar o main.
 */
public class TestesPlanejamento {

    private static int passou = 0;
    private static int falhou = 0;

    public static void main(String[] args) throws Exception {
        testeCasoPrincipal();
        testeCentavos();
        testeEntradasInvalidas();
        testeAlteracaoOrcamento();
        testeExclusaoDespesa();
        testeEdicaoDespesa();
        testeExclusaoParticipanteVinculado();
        testeSalvarECarregar();
        testeArquivoComProblema();
        testeSimulador();
        testeCenarioEquipe();

        System.out.println();
        System.out.println("Resultado: " + passou + " verificações OK, " + falhou + " falharam.");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    private static void verificar(String descricao, Object esperado, Object obtido) {
        boolean ok = esperado.equals(obtido);
        if (ok) {
            passou++;
        } else {
            falhou++;
        }
        System.out.printf("[%s] %s | esperado: %s | obtido: %s%n", ok ? " OK  " : "FALHOU", descricao, esperado, obtido);
    }

    private static String total(Planejamento p, int codigo) throws RegraNegocioException {
        return Dinheiro.formatar(p.totalDoParticipante(p.buscarParticipante(codigo)));
    }

    private static void titulo(String t) {
        System.out.println();
        System.out.println("== " + t + " ==");
    }

    // ------------------------------------------------------------

    static void testeCasoPrincipal() throws Exception {
        titulo("Caso de referência (seção 4)");
        Planejamento p = CasoReferencia.criar();
        Participante ana = p.buscarParticipante(1);
        Participante bruno = p.buscarParticipante(2);
        Participante carla = p.buscarParticipante(3);

        String[] esperadoAna = { "R$ 30,00", "R$ 20,00", "R$ 15,00", "R$ 10,00" };
        String[] esperadoBruno = { "R$ 30,00", "R$ 20,00", "R$ 0,00", "R$ 10,00" };
        for (int i = 0; i < 4; i++) {
            Despesa d = p.getDespesa(i);
            verificar("Ana - " + d.getDescricao(), esperadoAna[i], Dinheiro.formatar(d.valorDe(ana)));
            verificar("Bruno - " + d.getDescricao(), esperadoBruno[i], Dinheiro.formatar(d.valorDe(bruno)));
            verificar("Carla - " + d.getDescricao(), esperadoAna[i], Dinheiro.formatar(d.valorDe(carla)));
        }
        verificar("Total Ana", "R$ 75,00", total(p, 1));
        verificar("Total Bruno", "R$ 60,00", total(p, 2));
        verificar("Total Carla", "R$ 75,00", total(p, 3));
        verificar("Custo total", "R$ 210,00", Dinheiro.formatar(p.custoTotal()));
        verificar("Situação Ana", "Excede em R$ 5,00", p.situacao(ana));
        verificar("Situação Bruno (igual ao limite)", "Dentro do orçamento", p.situacao(bruno));
        verificar("Situação Carla", "Excede em R$ 5,00", p.situacao(carla));
    }

    static void testeCentavos() throws Exception {
        titulo("Centavos no rateio");
        Planejamento p = new Planejamento("Teste centavos");
        p.cadastrarParticipante(3, "Carla", 0);
        p.cadastrarParticipante(1, "Ana", 0);
        p.cadastrarParticipante(2, "Bruno", 0);
        // de propósito passo fora de ordem pra ver se ordena pelo código
        p.adicionarDespesa(new DespesaFixa("Teste", 10000,
                Arrays.asList(p.buscarParticipante(3), p.buscarParticipante(1), p.buscarParticipante(2))));
        verificar("Código 1", "R$ 33,34", total(p, 1));
        verificar("Código 2", "R$ 33,33", total(p, 2));
        verificar("Código 3", "R$ 33,33", total(p, 3));
        verificar("Soma", "R$ 100,00", Dinheiro.formatar(p.custoTotal()));
    }

    static void testeEntradasInvalidas() throws Exception {
        titulo("Entradas e vínculos inválidos");
        PlanejamentoController c = new PlanejamentoController(CasoReferencia.criar(), new ArquivoPersistencia());
        Planejamento p = c.getPlanejamento();

        verificar("Despesa sem participantes é recusada", true,
                recusa(() -> c.salvarDespesa(-1, "Pizza", "40,00", PlanejamentoController.TIPO_FIXA, Arrays.asList())));
        verificar("Valor negativo é recusado", true,
                recusa(() -> c.salvarDespesa(-1, "Pizza", "-40", PlanejamentoController.TIPO_FIXA, Arrays.asList(1, 2))));
        verificar("Valor zero é recusado", true,
                recusa(() -> c.salvarDespesa(-1, "Pizza", "0", PlanejamentoController.TIPO_FIXA, Arrays.asList(1, 2))));
        verificar("Descrição vazia é recusada", true,
                recusa(() -> c.salvarDespesa(-1, "  ", "40", PlanejamentoController.TIPO_FIXA, Arrays.asList(1, 2))));
        verificar("Valor vazio é recusado", true,
                recusa(() -> c.salvarDespesa(-1, "Pizza", "", PlanejamentoController.TIPO_FIXA, Arrays.asList(1, 2))));
        verificar("Valor com letras é recusado", true,
                recusa(() -> c.salvarDespesa(-1, "Pizza", "abc", PlanejamentoController.TIPO_FIXA, Arrays.asList(1, 2))));
        verificar("Participante repetido é recusado", true,
                recusa(() -> c.salvarDespesa(-1, "Pizza", "40", PlanejamentoController.TIPO_FIXA, Arrays.asList(1, 1))));
        verificar("Código duplicado é recusado", true,
                recusa(() -> c.cadastrarParticipante("1", "Outra Ana", "50")));
        verificar("Orçamento negativo é recusado", true,
                recusa(() -> c.cadastrarParticipante("4", "Davi", "-1")));
        verificar("Nome vazio é recusado", true,
                recusa(() -> c.cadastrarParticipante("4", "", "50")));
        verificar("Alteração com nome vazio é recusada", true,
                recusa(() -> c.alterarParticipante(1, "", "100")));

        // nada disso pode ter mudado o estado
        verificar("Continua com 4 despesas", 4, p.getDespesas().size());
        verificar("Continua com 3 participantes", 3, p.getParticipantes().size());
        verificar("Nome da Ana não mudou", "Ana", p.buscarParticipante(1).getNome());
        verificar("Orçamento da Ana não mudou", "R$ 70,00", Dinheiro.formatar(p.buscarParticipante(1).getOrcamento()));
        verificar("Custo total não mudou", "R$ 210,00", Dinheiro.formatar(p.custoTotal()));
    }

    static void testeAlteracaoOrcamento() throws Exception {
        titulo("Alteração de orçamento");
        PlanejamentoController c = new PlanejamentoController(CasoReferencia.criar(), new ArquivoPersistencia());
        c.alterarParticipante(1, "Ana", "80,00");
        Planejamento p = c.getPlanejamento();
        verificar("Total da Ana continua", "R$ 75,00", total(p, 1));
        verificar("Ana agora dentro do orçamento", "Dentro do orçamento", p.situacao(p.buscarParticipante(1)));
    }

    static void testeExclusaoDespesa() throws Exception {
        titulo("Exclusão de despesa");
        PlanejamentoController c = new PlanejamentoController(CasoReferencia.criar(), new ArquivoPersistencia());
        c.excluirDespesa(2); // atividade recreativa
        Planejamento p = c.getPlanejamento();
        verificar("Total Ana", "R$ 60,00", total(p, 1));
        verificar("Total Bruno", "R$ 60,00", total(p, 2));
        verificar("Total Carla", "R$ 60,00", total(p, 3));
        verificar("Custo total", "R$ 180,00", Dinheiro.formatar(p.custoTotal()));
    }

    static void testeEdicaoDespesa() throws Exception {
        titulo("Edição de despesa (recalcula)");
        PlanejamentoController c = new PlanejamentoController(CasoReferencia.criar(), new ArquivoPersistencia());
        // transporte passa a ser por pessoa de R$ 25,00
        c.salvarDespesa(0, "Transporte", "25,00", PlanejamentoController.TIPO_POR_PESSOA, Arrays.asList(1, 2, 3));
        Planejamento p = c.getPlanejamento();
        verificar("Tipo mudou", "Por pessoa", p.getDespesa(0).getTipo());
        verificar("Total Ana", "R$ 70,00", total(p, 1));
        verificar("Total Bruno", "R$ 55,00", total(p, 2));
        verificar("Custo total", "R$ 195,00", Dinheiro.formatar(p.custoTotal()));
    }

    static void testeExclusaoParticipanteVinculado() throws Exception {
        titulo("Exclusão de participante");
        PlanejamentoController c = new PlanejamentoController(CasoReferencia.criar(), new ArquivoPersistencia());
        verificar("Não exclui participante com despesa", true, recusa(() -> c.excluirParticipante(2)));
        verificar("Bruno continua cadastrado", 3, c.getPlanejamento().getParticipantes().size());
        c.cadastrarParticipante("4", "Davi", "30");
        c.excluirParticipante(4);
        verificar("Exclui participante sem despesa", 3, c.getPlanejamento().getParticipantes().size());
    }

    static void testeSalvarECarregar() throws Exception {
        titulo("Salvar e reiniciar");
        File arquivo = File.createTempFile("teste-planejamento", ".dat");
        arquivo.deleteOnExit();

        PlanejamentoController c1 = new PlanejamentoController(CasoReferencia.criar(), new ArquivoPersistencia());
        c1.salvar(arquivo);

        // simula reiniciar o programa: controller novo, planejamento vazio
        PlanejamentoController c2 = new PlanejamentoController(new Planejamento("vazio"), new ArquivoPersistencia());
        c2.carregar(arquivo);
        Planejamento p = c2.getPlanejamento();

        verificar("Nome", "Passeio da turma", p.getNome());
        verificar("Participantes (sem duplicar)", 3, p.getParticipantes().size());
        verificar("Despesas (sem duplicar)", 4, p.getDespesas().size());
        verificar("Total Ana", "R$ 75,00", total(p, 1));
        verificar("Total Bruno", "R$ 60,00", total(p, 2));
        verificar("Total Carla", "R$ 75,00", total(p, 3));
        verificar("Custo total", "R$ 210,00", Dinheiro.formatar(p.custoTotal()));
        // o participante dentro da despesa tem que ser o MESMO objeto do planejamento
        boolean mesmoObjeto = p.getDespesa(0).getParticipantes().get(0) == p.buscarParticipante(1);
        verificar("Vínculo despesa-participante preservado", true, mesmoObjeto);

        // carregar duas vezes não pode duplicar nada
        c2.carregar(arquivo);
        verificar("Carregar de novo não duplica", 4, c2.getPlanejamento().getDespesas().size());
    }

    static void testeArquivoComProblema() throws Exception {
        titulo("Problema no arquivo");
        PlanejamentoController c = new PlanejamentoController(CasoReferencia.criar(), new ArquivoPersistencia());
        Planejamento antes = c.getPlanejamento();

        verificar("Arquivo ausente gera erro", true, recusaArquivo(() -> c.carregar(new File("nao_existe_123.dat"))));
        verificar("Planejamento mantido após arquivo ausente", true, c.getPlanejamento() == antes);

        File invalido = File.createTempFile("invalido", ".dat");
        invalido.deleteOnExit();
        try (FileWriter w = new FileWriter(invalido)) {
            w.write("isso não é um planejamento");
        }
        verificar("Arquivo inválido gera erro", true, recusaArquivo(() -> c.carregar(invalido)));
        verificar("Planejamento mantido após arquivo inválido", true, c.getPlanejamento() == antes);

        c.novoPlanejamento("Vazio");
        verificar("Planejamento vazio pode ser iniciado", 0, c.getPlanejamento().getParticipantes().size());
    }

    static void testeSimulador() throws Exception {
        titulo("Simulador de alternativas (extra)");
        PlanejamentoController c = new PlanejamentoController(CasoReferencia.criarComClassificacao(), new ArquivoPersistencia());
        Planejamento p = c.getPlanejamento();
        ResultadoSimulacao r = c.simular();

        verificar("Tem solução", true, r.temSolucao());
        verificar("Retirou a sobremesa", "Sobremesa", r.getRetiradas().get(0).getDescricao());
        verificar("Só uma retirada", 1, r.getRetiradas().size());
        verificar("Ana", "R$ 65,00", Dinheiro.formatar(r.getTotalDe(p.buscarParticipante(1))));
        verificar("Bruno", "R$ 50,00", Dinheiro.formatar(r.getTotalDe(p.buscarParticipante(2))));
        verificar("Carla", "R$ 65,00", Dinheiro.formatar(r.getTotalDe(p.buscarParticipante(3))));
        verificar("Total", "R$ 180,00", Dinheiro.formatar(r.getCustoTotal()));
        verificar("Original não foi alterado", "R$ 210,00", Dinheiro.formatar(p.custoTotal()));

        c.alterarParticipante(1, "Ana", "40,00");
        ResultadoSimulacao r2 = c.simular();
        verificar("Ana com R$ 40,00: sem solução", false, r2.temSolucao());
        verificar("Essenciais da Ana custam R$ 50,00", "R$ 50,00", Dinheiro.formatar(r2.getTotalDe(p.buscarParticipante(1))));
        System.out.println("   mensagem: " + r2.getProblemas());
    }

    static void testeCenarioEquipe() throws Exception {
        titulo("Cenário da equipe: jantar no Esttaleiro");
        PlanejamentoController c = new PlanejamentoController(CenarioEquipe.criar(), new ArquivoPersistencia());
        Planejamento p = c.getPlanejamento();

        Despesa carro1 = p.getDespesa(0);
        verificar("Uber carro 1 - Matheus (cód. 1 recebe centavo)", "R$ 9,27", Dinheiro.formatar(carro1.valorDe(p.buscarParticipante(1))));
        verificar("Uber carro 1 - Felipe (cód. 2 recebe centavo)", "R$ 9,27", Dinheiro.formatar(carro1.valorDe(p.buscarParticipante(2))));
        verificar("Uber carro 1 - Cibely", "R$ 9,26", Dinheiro.formatar(carro1.valorDe(p.buscarParticipante(3))));
        verificar("Uber carro 1 - Daniel não participa", "R$ 0,00", Dinheiro.formatar(carro1.valorDe(p.buscarParticipante(5))));
        Despesa tacos = p.getDespesa(5);
        verificar("Tacos - Matheus (cód. 1 recebe centavo)", "R$ 19,34", Dinheiro.formatar(tacos.valorDe(p.buscarParticipante(1))));
        verificar("Tacos - Daniel", "R$ 19,33", Dinheiro.formatar(tacos.valorDe(p.buscarParticipante(5))));

        verificar("Total Matheus", "R$ 168,59", total(p, 1));
        verificar("Total Felipe", "R$ 210,58", total(p, 2));
        verificar("Total Cibely", "R$ 191,24", total(p, 3));
        verificar("Total José Airton", "R$ 197,68", total(p, 4));
        verificar("Total Daniel", "R$ 175,01", total(p, 5));
        verificar("Custo total", "R$ 943,10", Dinheiro.formatar(p.custoTotal()));
        verificar("Situação Cibely", "Excede em R$ 11,24", p.situacao(p.buscarParticipante(3)));
        verificar("Situação José Airton", "Excede em R$ 7,68", p.situacao(p.buscarParticipante(4)));
        verificar("Situação Felipe", "Dentro do orçamento", p.situacao(p.buscarParticipante(2)));

        ResultadoSimulacao r = c.simular();
        verificar("Simulador: tem solução", true, r.temSolucao());
        verificar("Simulador: retira só o drink", "Aperol Spritz", r.getRetiradas().get(0).getDescricao());
        verificar("Simulador: 1 retirada", 1, r.getRetiradas().size());
        verificar("Simulador: soma das prioridades", 1, r.getSomaPrioridades());
        verificar("Simulador: Cibely", "R$ 149,24", Dinheiro.formatar(r.getTotalDe(p.buscarParticipante(3))));
        verificar("Simulador: José Airton", "R$ 155,68", Dinheiro.formatar(r.getTotalDe(p.buscarParticipante(4))));
        verificar("Simulador: total", "R$ 817,10", Dinheiro.formatar(r.getCustoTotal()));
        verificar("Simulador: original preservado", "R$ 943,10", Dinheiro.formatar(p.custoTotal()));

        c.alterarParticipante(5, "Daniel", "150,00");
        ResultadoSimulacao r2 = c.simular();
        verificar("Daniel com R$ 150,00: sem solução", false, r2.temSolucao());
        verificar("Essenciais do Daniel custam R$ 155,68", "R$ 155,68", Dinheiro.formatar(r2.getTotalDe(p.buscarParticipante(5))));
        System.out.println("   mensagem: " + r2.getProblemas());
    }

    // ------------------------------------------------------------

    interface Acao {
        void executar() throws Exception;
    }

    private static boolean recusa(Acao acao) {
        try {
            acao.executar();
            return false;
        } catch (RegraNegocioException e) {
            System.out.println("   mensagem: " + e.getMessage());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean recusaArquivo(Acao acao) {
        try {
            acao.executar();
            return false;
        } catch (PersistenciaException e) {
            System.out.println("   mensagem: " + e.getMessage());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
