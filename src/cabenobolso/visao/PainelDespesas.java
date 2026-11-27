package cabenobolso.visao;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import cabenobolso.controle.PlanejamentoController;
import cabenobolso.modelo.Despesa;
import cabenobolso.modelo.Dinheiro;
import cabenobolso.modelo.Participante;
import cabenobolso.modelo.RegraNegocioException;

public class PainelDespesas extends JPanel {

    private static final long serialVersionUID = 1L;

    private final PlanejamentoController controller;

    private final JTextField txtDescricao = new JTextField(20);
    private final JTextField txtValor = new JTextField(10);
    private final JRadioButton rbFixa = new JRadioButton("Fixa: o valor é dividido entre os marcados");
    private final JRadioButton rbPorPessoa = new JRadioButton("Por pessoa: cada marcado paga o valor inteiro");

    // um checkbox para cada participante (mais fácil que selecionar com Ctrl)
    private final JPanel painelCheckboxes = new JPanel();
    private final Map<Integer, JCheckBox> checkboxes = new LinkedHashMap<>();

    private final Botao btnAdicionar = new Botao("Adicionar", Botao.Tipo.PRIMARIO);
    private final Botao btnSalvar = new Botao("Salvar alteração", Botao.Tipo.PRIMARIO);
    private final Botao btnExcluir = new Botao("Excluir", Botao.Tipo.PERIGO);
    private final Botao btnLimpar = new Botao("Limpar", Botao.Tipo.SECUNDARIO);

    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[] { "Descrição", "Tipo", "Valor informado", "Participantes", "Custo total" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public PainelDespesas(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Estilo.cabecalhoPagina("Despesas",
                "Cadastre os gastos do passeio e marque quem participa de cada um."), BorderLayout.NORTH);
        topo.add(Estilo.cartao("Dados da despesa", montarFormulario()), BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        Estilo.configurarTabela(tabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherComSelecionada();
            }
        });
        add(Estilo.cartao("Despesas cadastradas", Estilo.rolagem(tabela)), BorderLayout.CENTER);

        btnAdicionar.addActionListener(e -> salvar(-1));
        btnSalvar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                mostrarErro("Selecione uma despesa na tabela para alterar.");
            } else {
                salvar(linha);
            }
        });
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());

        atualizar();
    }

    private JPanel montarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        Estilo.campo(txtDescricao);
        Estilo.campo(txtValor);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 6, 16);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        // coluna da esquerda: descrição, valor e tipo
        JPanel esquerda = new JPanel(new GridBagLayout());
        esquerda.setOpaque(false);
        GridBagConstraints e = new GridBagConstraints();
        e.insets = new Insets(0, 0, 6, 12);
        e.anchor = GridBagConstraints.WEST;
        e.fill = GridBagConstraints.HORIZONTAL;
        e.gridx = 0; e.gridy = 0; e.weightx = 1;
        esquerda.add(Estilo.rotulo("Descrição"), e);
        e.gridx = 1; e.weightx = 0;
        esquerda.add(Estilo.rotulo("Valor (R$)"), e);
        e.gridx = 0; e.gridy = 1; e.weightx = 1;
        txtDescricao.setPreferredSize(new Dimension(260, 38));
        esquerda.add(txtDescricao, e);
        e.gridx = 1; e.weightx = 0;
        txtValor.setPreferredSize(new Dimension(130, 38));
        esquerda.add(txtValor, e);

        e.gridx = 0; e.gridy = 2; e.gridwidth = 2;
        e.insets = new Insets(8, 0, 4, 12);
        esquerda.add(Estilo.rotulo("Tipo de divisão"), e);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbFixa);
        grupo.add(rbPorPessoa);
        rbFixa.setSelected(true);
        JPanel tipos = new JPanel(new GridLayout(2, 1, 0, 2));
        tipos.setOpaque(false);
        for (JRadioButton rb : new JRadioButton[] { rbFixa, rbPorPessoa }) {
            rb.setOpaque(false);
            rb.setFont(Estilo.FONTE_NORMAL);
            rb.setForeground(Estilo.TEXTO);
            tipos.add(rb);
        }
        e.gridy = 3;
        e.insets = new Insets(0, 0, 0, 12);
        esquerda.add(tipos, e);

        // coluna da direita: participantes com checkbox
        JPanel direita = new JPanel(new BorderLayout(0, 6));
        direita.setOpaque(false);
        direita.add(Estilo.rotulo("Quem participa?"), BorderLayout.NORTH);
        painelCheckboxes.setLayout(new BoxLayout(painelCheckboxes, BoxLayout.Y_AXIS));
        painelCheckboxes.setBackground(Estilo.BRANCO);
        painelCheckboxes.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JScrollPane scroll = Estilo.rolagem(painelCheckboxes);
        scroll.setPreferredSize(new Dimension(250, 130));
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        direita.add(scroll, BorderLayout.CENTER);
        JPanel atalhos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        atalhos.setOpaque(false);
        JLabel todos = linkTexto("Marcar todos", true);
        JLabel nenhum = linkTexto("Desmarcar", false);
        atalhos.add(todos);
        atalhos.add(new JLabel("   "));
        atalhos.add(nenhum);
        direita.add(atalhos, BorderLayout.SOUTH);

        c.gridx = 0; c.gridy = 0; c.weightx = 1;
        form.add(esquerda, c);
        c.gridx = 1; c.weightx = 0; c.insets = new Insets(0, 0, 6, 0);
        form.add(direita, c);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(btnAdicionar);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);
        botoes.setBorder(BorderFactory.createEmptyBorder(10, -10, 0, 0));
        c.gridx = 0; c.gridy = 1; c.gridwidth = 2;
        form.add(botoes, c);
        return form;
    }

    private JLabel linkTexto(String texto, boolean marcar) {
        JLabel l = new JLabel(texto);
        l.setFont(Estilo.FONTE_PEQUENA);
        l.setForeground(Estilo.PRINCIPAL);
        l.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        l.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent ev) {
                for (JCheckBox cb : checkboxes.values()) {
                    cb.setSelected(marcar);
                }
            }
        });
        return l;
    }

    private String tipoSelecionado() {
        return rbFixa.isSelected() ? PlanejamentoController.TIPO_FIXA : PlanejamentoController.TIPO_POR_PESSOA;
    }

    private void salvar(int indice) {
        List<Integer> codigos = new ArrayList<>();
        for (Map.Entry<Integer, JCheckBox> item : checkboxes.entrySet()) {
            if (item.getValue().isSelected()) {
                codigos.add(item.getKey());
            }
        }
        try {
            controller.salvarDespesa(indice, txtDescricao.getText(), txtValor.getText(), tipoSelecionado(), codigos);
            limpar();
        } catch (RegraNegocioException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione uma despesa na tabela para excluir.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this, "Excluir a despesa selecionada?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.excluirDespesa(linha);
            limpar();
        } catch (RegraNegocioException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void preencherComSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        try {
            Despesa d = controller.getPlanejamento().getDespesa(linha);
            txtDescricao.setText(d.getDescricao());
            txtValor.setText(Dinheiro.paraTexto(d.getValor()));
            if (PlanejamentoController.TIPO_FIXA.equals(d.getTipo())) {
                rbFixa.setSelected(true);
            } else {
                rbPorPessoa.setSelected(true);
            }
            for (Participante p : controller.getPlanejamento().getParticipantes()) {
                JCheckBox cb = checkboxes.get(p.getCodigo());
                if (cb != null) {
                    cb.setSelected(d.envolve(p));
                }
            }
        } catch (RegraNegocioException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void limpar() {
        tabela.clearSelection();
        txtDescricao.setText("");
        txtValor.setText("");
        rbFixa.setSelected(true);
        for (JCheckBox cb : checkboxes.values()) {
            cb.setSelected(false);
        }
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, Estilo.mensagem(msg), "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public void atualizar() {
        checkboxes.clear();
        painelCheckboxes.removeAll();
        List<Participante> participantes = controller.getPlanejamento().getParticipantes();
        if (participantes.isEmpty()) {
            JLabel vazio = Estilo.textoCinza("Cadastre participantes primeiro.");
            vazio.setFont(Estilo.FONTE_PEQUENA);
            painelCheckboxes.add(vazio);
        }
        for (Participante p : participantes) {
            JCheckBox cb = new JCheckBox(p.getCodigo() + " - " + p.getNome());
            cb.setOpaque(false);
            cb.setFont(Estilo.FONTE_NORMAL);
            cb.setForeground(Estilo.TEXTO);
            checkboxes.put(p.getCodigo(), cb);
            painelCheckboxes.add(cb);
        }
        painelCheckboxes.revalidate();
        painelCheckboxes.repaint();

        modeloTabela.setRowCount(0);
        for (Despesa d : controller.getPlanejamento().getDespesas()) {
            modeloTabela.addRow(new Object[] { d.getDescricao(), d.getTipo(), Dinheiro.formatar(d.getValor()),
                    d.getNomesParticipantes(), Dinheiro.formatar(d.getCustoTotal()) });
        }
    }
}
