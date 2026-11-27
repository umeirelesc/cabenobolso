package cabenobolso.visao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import cabenobolso.controle.PlanejamentoController;
import cabenobolso.modelo.Despesa;
import cabenobolso.modelo.Dinheiro;
import cabenobolso.modelo.Participante;
import cabenobolso.modelo.Planejamento;

public class PainelResumo extends JPanel {

    private static final long serialVersionUID = 1L;

    private final PlanejamentoController controller;

    // tabela 1: um resumo por participante (com barra de uso do orçamento)
    private final DefaultTableModel modeloPessoas = new DefaultTableModel(
            new Object[] { "Participante", "Total a pagar", "Orçamento", "Uso do orçamento", "Situação" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    // tabela 2: quanto cada um paga em cada despesa (a última linha é o total de cada despesa)
    private final DefaultTableModel modeloDetalhe = new DefaultTableModel() {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelaPessoas = new JTable(modeloPessoas);
    private final JTable tabelaDetalhe = new JTable(modeloDetalhe);

    private final JLabel lblCustoTotal = new JLabel();
    private final JLabel lblQtdParticipantes = new JLabel();
    private final JLabel lblQtdDespesas = new JLabel();
    private final JLabel lblAcimaOrcamento = new JLabel();

    public PainelResumo(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(Estilo.FUNDO);
        // o conteúdo fica dentro de uma página com rolagem, assim as tabelas mostram todas as linhas
        Estilo.PaginaRolavel pagina = new Estilo.PaginaRolavel();
        pagina.setLayout(new BorderLayout(0, 16));
        pagina.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        javax.swing.JScrollPane rolagem = new javax.swing.JScrollPane(pagina);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(Estilo.FUNDO);
        Estilo.barrasFinas(rolagem, Estilo.FUNDO);
        add(rolagem, BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Estilo.cabecalhoPagina("Resumo",
                "Veja quanto cada um vai gastar e quem passou do orçamento."), BorderLayout.NORTH);
        JPanel indicadores = new JPanel(new GridLayout(1, 4, 14, 0));
        indicadores.setOpaque(false);
        indicadores.add(criarIndicador("Custo total", lblCustoTotal, Estilo.PRINCIPAL));
        indicadores.add(criarIndicador("Participantes", lblQtdParticipantes, Estilo.AZUL));
        indicadores.add(criarIndicador("Despesas", lblQtdDespesas, Estilo.ROXO));
        indicadores.add(criarIndicador("Acima do orçamento", lblAcimaOrcamento, Estilo.VERMELHO));
        topo.add(indicadores, BorderLayout.CENTER);
        JPanel colunas = new JPanel(new BorderLayout(0, 16));
        colunas.setOpaque(false);
        colunas.add(topo, BorderLayout.NORTH);
        pagina.add(colunas, BorderLayout.NORTH);

        Estilo.configurarTabela(tabelaPessoas);
        Estilo.configurarTabela(tabelaDetalhe);
        tabelaPessoas.setRowHeight(38);
        tabelaDetalhe.getTableHeader().setPreferredSize(new java.awt.Dimension(10, 46));
        tabelaPessoas.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabelaPessoas.getColumnModel().getColumn(3).setCellRenderer(new RendererBarra());
        tabelaPessoas.getColumnModel().getColumn(4).setCellRenderer(new RendererSituacao());
        tabelaPessoas.getColumnModel().getColumn(3).setPreferredWidth(200);
        tabelaPessoas.getColumnModel().getColumn(4).setPreferredWidth(190);

        // última linha (TOTAL) em negrito
        tabelaDetalhe.setDefaultRenderer(Object.class, new Estilo.RendererCelula() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco,
                    int linha, int coluna) {
                super.getTableCellRendererComponent(t, valor, sel, foco, linha, coluna);
                if (coluna > 0) {
                    setHorizontalAlignment(RIGHT);
                }
                boolean ultima = linha == t.getRowCount() - 1;
                boolean colunaTotal = coluna == t.getColumnCount() - 1;
                if (ultima || colunaTotal) {
                    setFont(Estilo.FONTE_NEGRITO);
                }
                if (ultima && !sel) {
                    setBackground(Estilo.CINZA_CLARO);
                }
                return this;
            }
        });

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(Estilo.cartao("Situação de cada participante", Estilo.tabelaCompleta(tabelaPessoas)), BorderLayout.NORTH);
        centro.add(Estilo.cartao("Quanto cada um paga em cada despesa (valores em R$)", Estilo.tabelaCompleta(tabelaDetalhe)), BorderLayout.CENTER);
        colunas.add(centro, BorderLayout.CENTER);

        atualizar();
    }

    private JPanel criarIndicador(String titulo, JLabel valor, Color cor) {
        PainelArredondado cartao = new PainelArredondado();
        cartao.setLayout(new BorderLayout(0, 4));
        cartao.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JPanel faixa = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Estilo.suavizar(g2);
                g2.setColor(cor);
                g2.fillRoundRect(0, 0, 28, 5, 5, 5);
                g2.dispose();
            }
        };
        faixa.setOpaque(false);
        faixa.setPreferredSize(new java.awt.Dimension(28, 12));
        JLabel lblTitulo = Estilo.textoCinza(titulo);
        lblTitulo.setFont(Estilo.fonte(Font.PLAIN, 13));
        valor.setFont(Estilo.fonte(Font.BOLD, 26));
        valor.setForeground(Estilo.TEXTO);
        JPanel textos = new JPanel(new BorderLayout(0, 2));
        textos.setOpaque(false);
        textos.add(lblTitulo, BorderLayout.NORTH);
        textos.add(valor, BorderLayout.CENTER);
        cartao.add(faixa, BorderLayout.NORTH);
        cartao.add(textos, BorderLayout.CENTER);
        return cartao;
    }

    public void atualizar() {
        Planejamento plan = controller.getPlanejamento();
        List<Despesa> despesas = plan.getDespesas();
        List<Participante> pessoas = plan.getParticipantes();

        // ----- tabela por participante -----
        modeloPessoas.setRowCount(0);
        int acima = 0;
        for (Participante p : pessoas) {
            long total = plan.totalDoParticipante(p);
            double uso = p.getOrcamento() == 0 ? (total > 0 ? 9.99 : 0) : (double) total / p.getOrcamento();
            modeloPessoas.addRow(new Object[] { p.getCodigo() + " - " + p.getNome(), Dinheiro.formatar(total),
                    Dinheiro.formatar(p.getOrcamento()), uso, plan.situacao(p) });
            if (!plan.dentroDoOrcamento(p)) {
                acima++;
            }
        }

        // ----- tabela de detalhe -----
        Object[] colunas = new Object[despesas.size() + 2];
        colunas[0] = "Participante";
        for (int i = 0; i < despesas.size(); i++) {
            colunas[i + 1] = despesas.get(i).getDescricao();
        }
        colunas[colunas.length - 1] = "Total";
        modeloDetalhe.setColumnIdentifiers(colunas);
        modeloDetalhe.setRowCount(0);
        tabelaDetalhe.getColumnModel().getColumn(0).setPreferredWidth(120);
        tabelaDetalhe.getColumnModel().getColumn(colunas.length - 1).setPreferredWidth(90);
        for (Participante p : pessoas) {
            Object[] linha = new Object[colunas.length];
            linha[0] = p.getNome();
            for (int i = 0; i < despesas.size(); i++) {
                linha[i + 1] = Dinheiro.paraTexto(despesas.get(i).valorDe(p));
            }
            linha[colunas.length - 1] = Dinheiro.paraTexto(plan.totalDoParticipante(p));
            modeloDetalhe.addRow(linha);
        }
        if (!pessoas.isEmpty()) {
            Object[] linhaTotal = new Object[colunas.length];
            linhaTotal[0] = "TOTAL";
            for (int i = 0; i < despesas.size(); i++) {
                linhaTotal[i + 1] = Dinheiro.paraTexto(despesas.get(i).getCustoTotal());
            }
            linhaTotal[colunas.length - 1] = Dinheiro.paraTexto(plan.custoTotal());
            modeloDetalhe.addRow(linhaTotal);
        }

        lblCustoTotal.setText(Dinheiro.formatar(plan.custoTotal()));
        lblQtdParticipantes.setText(String.valueOf(pessoas.size()));
        lblQtdDespesas.setText(String.valueOf(despesas.size()));
        lblAcimaOrcamento.setText(String.valueOf(acima));
        lblAcimaOrcamento.setForeground(acima > 0 ? Estilo.VERMELHO : Estilo.PRINCIPAL);
        revalidate();
        repaint();
    }

    // barra que mostra quanto do orçamento a pessoa vai usar
    static class RendererBarra extends JComponent implements TableCellRenderer {

        private static final long serialVersionUID = 1L;
        private double uso;
        private boolean selecionada;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco,
                int linha, int coluna) {
            uso = valor instanceof Double ? (Double) valor : 0;
            selecionada = sel;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Estilo.suavizar(g2);
            g2.setColor(selecionada ? Estilo.VERDE_CLARO : Estilo.BRANCO);
            g2.fillRect(0, 0, getWidth(), getHeight());

            int largura = getWidth() - 74;
            int y = getHeight() / 2 - 4;
            g2.setColor(new Color(229, 231, 235));
            g2.fillRoundRect(12, y, largura, 8, 8, 8);
            Color cor = uso > 1.0 ? Estilo.VERMELHO : (uso >= 0.9 ? Estilo.AMARELO : Estilo.PRINCIPAL);
            g2.setColor(cor);
            g2.fillRoundRect(12, y, (int) (largura * Math.min(uso, 1.0)), 8, 8, 8);

            String texto = Math.round(uso * 100) + "%";
            g2.setFont(Estilo.fonte(Font.BOLD, 12));
            g2.setColor(cor);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, getWidth() - 12 - fm.stringWidth(texto), getHeight() / 2 + fm.getAscent() / 2 - 2);
            g2.dispose();
        }
    }

    // "etiqueta" colorida: verde se está dentro, vermelha se passou
    static class RendererSituacao extends JComponent implements TableCellRenderer {

        private static final long serialVersionUID = 1L;
        private String texto = "";
        private boolean selecionada;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco,
                int linha, int coluna) {
            texto = valor == null ? "" : valor.toString();
            selecionada = sel;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Estilo.suavizar(g2);
            g2.setColor(selecionada ? Estilo.VERDE_CLARO : Estilo.BRANCO);
            g2.fillRect(0, 0, getWidth(), getHeight());
            boolean excede = texto.startsWith("Excede");
            g2.setFont(Estilo.fonte(Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(texto) + 22;
            int h = 24;
            int y = (getHeight() - h) / 2;
            g2.setColor(excede ? Estilo.VERMELHO_CLARO : Estilo.VERDE_CLARO);
            g2.fillRoundRect(12, y, w, h, h, h);
            g2.setColor(excede ? new Color(153, 27, 27) : new Color(21, 101, 52));
            g2.drawString(texto, 23, y + (h + fm.getAscent()) / 2 - 2);
            g2.dispose();
        }
    }
}
