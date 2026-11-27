package cabenobolso.visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import cabenobolso.controle.PlanejamentoController;
import cabenobolso.modelo.Dinheiro;
import cabenobolso.modelo.Participante;
import cabenobolso.modelo.RegraNegocioException;

public class PainelParticipantes extends JPanel {

    private static final long serialVersionUID = 1L;

    private final PlanejamentoController controller;

    private final JTextField txtCodigo = new JTextField(6);
    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtOrcamento = new JTextField(10);
    private final Botao btnCadastrar = new Botao("Cadastrar", Botao.Tipo.PRIMARIO);
    private final Botao btnAlterar = new Botao("Salvar alteração", Botao.Tipo.PRIMARIO);
    private final Botao btnExcluir = new Botao("Excluir", Botao.Tipo.PERIGO);
    private final Botao btnLimpar = new Botao("Limpar", Botao.Tipo.SECUNDARIO);
    private final JLabel lblQuantidade = Estilo.textoCinza("");

    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[] { "Código", "Nome", "Orçamento" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public PainelParticipantes(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        JPanel topo = new JPanel(new BorderLayout(0, 0));
        topo.setOpaque(false);
        topo.add(Estilo.cabecalhoPagina("Participantes",
                "Cadastre quem vai no passeio e quanto cada um pode gastar. "
                        + "Quer um exemplo pronto? Use Arquivo > Carregar exemplo."), BorderLayout.NORTH);
        topo.add(Estilo.cartao("Dados do participante", montarFormulario()), BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        Estilo.configurarTabela(tabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getColumnModel().getColumn(0).setMaxWidth(110);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherComSelecionado();
            }
        });

        JPanel tituloTabela = new JPanel(new BorderLayout());
        tituloTabela.setOpaque(false);
        JLabel t = new JLabel("Participantes cadastrados");
        t.setFont(Estilo.FONTE_SUBTITULO);
        tituloTabela.add(t, BorderLayout.WEST);
        tituloTabela.add(lblQuantidade, BorderLayout.EAST);
        PainelArredondado cartaoTabela = Estilo.cartao(null, Estilo.rolagem(tabela));
        cartaoTabela.add(tituloTabela, BorderLayout.NORTH);
        add(cartaoTabela, BorderLayout.CENTER);

        btnCadastrar.addActionListener(e -> cadastrar());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());

        atualizar();
    }

    private JPanel montarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        Estilo.campo(txtCodigo);
        Estilo.campo(txtNome);
        Estilo.campo(txtOrcamento);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 6, 14);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        adicionarCampo(form, c, 0, "Código", txtCodigo, 0.0, 110);
        adicionarCampo(form, c, 1, "Nome", txtNome, 1.0, 260);
        adicionarCampo(form, c, 2, "Orçamento (R$)", txtOrcamento, 0.0, 160);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(btnCadastrar);
        botoes.add(btnAlterar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);
        botoes.setBorder(BorderFactory.createEmptyBorder(10, -10, 0, 0));

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 3;
        c.weightx = 1;
        form.add(botoes, c);

        c.gridy = 3;
        JLabel dica = Estilo.textoCinza("Para alterar ou excluir, clique no participante na tabela abaixo.");
        dica.setFont(Estilo.FONTE_PEQUENA);
        dica.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        form.add(dica, c);
        return form;
    }

    private void adicionarCampo(JPanel form, GridBagConstraints c, int coluna, String rotulo, JComponent campo,
            double peso, int largura) {
        c.gridx = coluna;
        c.gridy = 0;
        c.weightx = peso;
        form.add(Estilo.rotulo(rotulo), c);
        c.gridy = 1;
        campo.setPreferredSize(new java.awt.Dimension(largura, 38));
        form.add(campo, c);
    }

    private void cadastrar() {
        try {
            controller.cadastrarParticipante(txtCodigo.getText(), txtNome.getText(), txtOrcamento.getText());
            limpar();
        } catch (RegraNegocioException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void alterar() {
        Integer codigo = codigoSelecionado();
        if (codigo == null) {
            mostrarErro("Selecione um participante na tabela para alterar.");
            return;
        }
        try {
            controller.alterarParticipante(codigo, txtNome.getText(), txtOrcamento.getText());
            limpar();
        } catch (RegraNegocioException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void excluir() {
        Integer codigo = codigoSelecionado();
        if (codigo == null) {
            mostrarErro("Selecione um participante na tabela para excluir.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this, "Excluir o participante " + codigo + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.excluirParticipante(codigo);
            limpar();
        } catch (RegraNegocioException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private Integer codigoSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return null;
        }
        return (Integer) modeloTabela.getValueAt(linha, 0);
    }

    private void preencherComSelecionado() {
        Integer codigo = codigoSelecionado();
        if (codigo == null) {
            return;
        }
        try {
            Participante p = controller.getPlanejamento().buscarParticipante(codigo);
            txtCodigo.setText(String.valueOf(p.getCodigo()));
            txtCodigo.setEditable(false); // código não pode ser alterado
            txtNome.setText(p.getNome());
            txtOrcamento.setText(Dinheiro.paraTexto(p.getOrcamento()));
        } catch (RegraNegocioException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void limpar() {
        tabela.clearSelection();
        txtCodigo.setEditable(true);
        txtCodigo.setText("");
        txtNome.setText("");
        txtOrcamento.setText("");
        txtCodigo.requestFocus();
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, Estilo.mensagem(msg), "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public void atualizar() {
        modeloTabela.setRowCount(0);
        for (Participante p : controller.getPlanejamento().getParticipantes()) {
            modeloTabela.addRow(new Object[] { p.getCodigo(), p.getNome(), Dinheiro.formatar(p.getOrcamento()) });
        }
        int qtd = modeloTabela.getRowCount();
        lblQuantidade.setText(qtd == 1 ? "1 participante" : qtd + " participantes");
        txtCodigo.setEditable(true);
    }
}
