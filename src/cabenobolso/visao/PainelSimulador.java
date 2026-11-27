package cabenobolso.visao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import cabenobolso.controle.PlanejamentoController;
import cabenobolso.modelo.Despesa;
import cabenobolso.modelo.Dinheiro;
import cabenobolso.modelo.Participante;
import cabenobolso.modelo.Planejamento;
import cabenobolso.modelo.RegraNegocioException;
import cabenobolso.modelo.ResultadoSimulacao;

// Tela do objetivo extra (seção 7 do enunciado)
public class PainelSimulador extends JPanel {

    private static final long serialVersionUID = 1L;

    private final PlanejamentoController controller;

    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[] { "Despesa", "Classificação", "Prioridade" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);
    private final javax.swing.JRadioButton rbEssencial = new javax.swing.JRadioButton("Essencial");
    private final javax.swing.JRadioButton rbOpcional = new javax.swing.JRadioButton("Opcional");
    private final JSpinner spPrioridade = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final Botao btnAplicar = new Botao("Aplicar", Botao.Tipo.SECUNDARIO);
    private final Botao btnSimular = new Botao("Simular alternativas", Botao.Tipo.PRIMARIO);
    private final JPanel areaResultado = new JPanel(new BorderLayout(0, 12));

    public PainelSimulador(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        add(Estilo.cabecalhoPagina("Simulador de alternativas",
                "Marque o que é opcional e descubra o que cortar para todo mundo caber no bolso. "
                        + "O planejamento original não é alterado."), BorderLayout.NORTH);

        // ----- lado esquerdo: classificação -----
        Estilo.configurarTabela(tabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(170);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(1).setMinWidth(140);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(2).setMaxWidth(120);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                boolean opcional = "Opcional".equals(modeloTabela.getValueAt(linha, 1));
                if (opcional) {
                    rbOpcional.setSelected(true);
                } else {
                    rbEssencial.setSelected(true);
                }
                spPrioridade.setEnabled(opcional);
                if (opcional) {
                    spPrioridade.setValue(Integer.valueOf(modeloTabela.getValueAt(linha, 2).toString()));
                }
            }
        });

        javax.swing.ButtonGroup grupo = new javax.swing.ButtonGroup();
        grupo.add(rbEssencial);
        grupo.add(rbOpcional);
        rbEssencial.setSelected(true);
        for (javax.swing.JRadioButton rb : new javax.swing.JRadioButton[] { rbEssencial, rbOpcional }) {
            rb.setOpaque(false);
            rb.setFont(Estilo.FONTE_NORMAL);
            rb.setForeground(Estilo.TEXTO);
            rb.addActionListener(e -> spPrioridade.setEnabled(rbOpcional.isSelected()));
        }
        spPrioridade.setFont(Estilo.FONTE_NORMAL);
        // duas linhas: tipo da despesa / prioridade + botão
        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linha1.setOpaque(false);
        linha1.add(rbEssencial);
        linha1.add(rbOpcional);
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linha2.setOpaque(false);
        linha2.add(Estilo.rotulo("Prioridade (só para opcional)"));
        spPrioridade.setPreferredSize(new java.awt.Dimension(64, 32));
        linha2.add(spPrioridade);
        linha2.add(btnAplicar);
        JPanel controles = new JPanel(new java.awt.GridLayout(2, 1, 0, 6));
        controles.setOpaque(false);
        controles.add(linha1);
        controles.add(linha2);
        controles.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));

        JLabel explica = Estilo.textoCinza("Clique numa despesa, escolha a classificação e clique em Aplicar.");
        explica.setFont(Estilo.FONTE_PEQUENA);

        JPanel topoEsquerda = new JPanel(new BorderLayout(0, 8));
        topoEsquerda.setOpaque(false);
        topoEsquerda.add(explica, BorderLayout.NORTH);
        topoEsquerda.add(controles, BorderLayout.CENTER);

        JPanel conteudoEsquerda = new JPanel(new BorderLayout(0, 12));
        conteudoEsquerda.setOpaque(false);
        conteudoEsquerda.add(topoEsquerda, BorderLayout.NORTH);
        conteudoEsquerda.add(Estilo.rolagem(tabela), BorderLayout.CENTER);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(btnSimular, BorderLayout.CENTER);
        conteudoEsquerda.add(rodape, BorderLayout.SOUTH);

        // ----- lado direito: resultado -----
        areaResultado.setOpaque(false);

        JPanel centro = new JPanel(new java.awt.GridLayout(1, 2, 16, 0));
        centro.setOpaque(false);
        centro.add(Estilo.cartao("1. Classifique as despesas", conteudoEsquerda));
        centro.add(Estilo.cartao("2. Resultado da simulação", areaResultado));
        add(centro, BorderLayout.CENTER);

        spPrioridade.setEnabled(false);
        btnAplicar.addActionListener(e -> aplicar());
        btnSimular.addActionListener(e -> simular());

        atualizar();
    }

    private void aplicar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma despesa na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean essencial = rbEssencial.isSelected();
        try {
            controller.classificarDespesa(linha, essencial, (Integer) spPrioridade.getValue());
            tabela.setRowSelectionInterval(linha, linha);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, Estilo.mensagem(ex.getMessage()), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simular() {
        try {
            mostrarResultado(controller.simular());
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, Estilo.mensagem(ex.getMessage()), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------- montagem do resultado ----------

    private void mostrarVazio() {
        areaResultado.removeAll();
        JLabel l = Estilo.textoCinza("Classifique as despesas e clique em \"Simular alternativas\".");
        l.setHorizontalAlignment(SwingConstants.CENTER);
        areaResultado.add(l, BorderLayout.CENTER);
        areaResultado.revalidate();
        areaResultado.repaint();
    }

    private void mostrarResultado(ResultadoSimulacao r) {
        Planejamento plan = controller.getPlanejamento();
        areaResultado.removeAll();

        // faixa de status
        PainelArredondado status = new PainelArredondado();
        status.setLayout(new BorderLayout(0, 2));
        status.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel titulo = new JLabel();
        titulo.setFont(Estilo.fonte(Font.BOLD, 16));
        JLabel detalhe = new JLabel();
        detalhe.setFont(Estilo.FONTE_NORMAL);
        if (r.temSolucao()) {
            status.setCores(Estilo.VERDE_CLARO, new Color(134, 239, 172));
            titulo.setText("Solução encontrada");
            titulo.setForeground(new Color(21, 101, 52));
            detalhe.setText("<html>Custo total: " + Dinheiro.formatar(plan.custoTotal()) + " &rarr; <b>"
                    + Dinheiro.formatar(r.getCustoTotal()) + "</b><br>Soma das prioridades mantidas: "
                    + r.getSomaPrioridades() + "</html>");
            detalhe.setForeground(new Color(21, 101, 52));
        } else {
            status.setCores(Estilo.VERMELHO_CLARO, new Color(252, 165, 165));
            titulo.setText("Não há solução");
            titulo.setForeground(new Color(153, 27, 27));
            detalhe.setText("<html>Mesmo só com as despesas essenciais alguém passa do orçamento.</html>");
            detalhe.setForeground(new Color(153, 27, 27));
        }
        status.add(titulo, BorderLayout.NORTH);
        status.add(detalhe, BorderLayout.CENTER);
        areaResultado.add(status, BorderLayout.NORTH);

        JPanel meio = new JPanel();
        meio.setOpaque(false);
        meio.setLayout(new BoxLayout(meio, BoxLayout.Y_AXIS));

        if (r.temSolucao()) {
            StringBuilder mantidas = new StringBuilder();
            for (Despesa d : r.getMantidas()) {
                mantidas.append(mantidas.length() > 0 ? ", " : "").append(d.getDescricao());
            }
            StringBuilder retiradas = new StringBuilder();
            for (Despesa d : r.getRetiradas()) {
                retiradas.append(retiradas.length() > 0 ? ", " : "").append(d.getDescricao());
            }
            meio.add(linhaInfo("Mantidas:", mantidas.toString(), new Color(21, 101, 52)));
            meio.add(linhaInfo("Retiradas:", retiradas.length() == 0 ? "nenhuma" : retiradas.toString(),
                    Estilo.VERMELHO));
        } else {
            for (String problema : r.getProblemas()) {
                meio.add(linhaInfo("•", problema, Estilo.VERMELHO));
            }
        }

        // tabela antes x depois
        DefaultTableModel modelo = new DefaultTableModel(new Object[] { "Nome", "Antes", "Depois", "Orçamento" }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Participante p : plan.getParticipantes()) {
            modelo.addRow(new Object[] { p.getNome(), Dinheiro.formatar(plan.totalDoParticipante(p)),
                    Dinheiro.formatar(r.getTotalDe(p)), Dinheiro.formatar(p.getOrcamento()) });
        }
        JTable tabelaResultado = new JTable(modelo);
        Estilo.configurarTabela(tabelaResultado);
        tabelaResultado.setRowHeight(30);

        JPanel baixo = new JPanel(new BorderLayout(0, 10));
        baixo.setOpaque(false);
        baixo.add(meio, BorderLayout.NORTH);
        baixo.add(Estilo.rolagem(tabelaResultado), BorderLayout.CENTER);
        areaResultado.add(baixo, BorderLayout.CENTER);

        areaResultado.revalidate();
        areaResultado.repaint();
    }

    private JPanel linhaInfo(String rotulo, String texto, Color cor) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel r = new JLabel(rotulo);
        r.setFont(Estilo.FONTE_NEGRITO);
        r.setForeground(cor);
        r.setVerticalAlignment(SwingConstants.TOP);
        JLabel t = new JLabel("<html>" + texto + "</html>");
        t.setFont(Estilo.FONTE_NORMAL);
        t.setForeground(Estilo.TEXTO);
        p.add(r, BorderLayout.WEST);
        p.add(t, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 0));
        return p;
    }

    public void atualizar() {
        modeloTabela.setRowCount(0);
        for (Despesa d : controller.getPlanejamento().getDespesas()) {
            modeloTabela.addRow(new Object[] { d.getDescricao(), d.isEssencial() ? "Essencial" : "Opcional",
                    d.isEssencial() ? "-" : d.getPrioridade() });
        }
        mostrarVazio();
    }
}
