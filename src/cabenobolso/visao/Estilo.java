package cabenobolso.visao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Cores, fontes e componentes visuais usados em todas as telas, pra manter o mesmo padrão.
public final class Estilo {

    // paleta
    public static final Color VERDE_ESCURO = new Color(20, 83, 45);   // menu lateral
    public static final Color PRINCIPAL = new Color(22, 163, 74);     // botões e destaques
    public static final Color PRINCIPAL_HOVER = new Color(21, 128, 61);
    public static final Color VERDE_CLARO = new Color(220, 252, 231);
    public static final Color FUNDO = new Color(243, 244, 246);
    public static final Color BRANCO = Color.WHITE;
    public static final Color BORDA = new Color(229, 231, 235);
    public static final Color TEXTO = new Color(17, 24, 39);
    public static final Color CINZA = new Color(107, 114, 128);
    public static final Color CINZA_CLARO = new Color(249, 250, 251);
    public static final Color VERMELHO = new Color(220, 38, 38);
    public static final Color VERMELHO_CLARO = new Color(254, 226, 226);
    public static final Color AMARELO = new Color(217, 119, 6);
    public static final Color AZUL = new Color(37, 99, 235);
    public static final Color ROXO = new Color(124, 58, 237);

    // usa Segoe UI no Windows; se não tiver, usa a fonte padrão
    public static final String FAMILIA = escolherFonte();

    public static final Font FONTE_NORMAL = new Font(FAMILIA, Font.PLAIN, 14);
    public static final Font FONTE_NEGRITO = new Font(FAMILIA, Font.BOLD, 14);
    public static final Font FONTE_PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font FONTE_TITULO = new Font(FAMILIA, Font.BOLD, 26);
    public static final Font FONTE_SUBTITULO = new Font(FAMILIA, Font.BOLD, 16);

    private Estilo() {
    }

    private static String escolherFonte() {
        List<String> disponiveis = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String nome : new String[] { "Segoe UI", "Inter", "Roboto", "Open Sans", "DejaVu Sans" }) {
            if (disponiveis.contains(nome)) {
                return nome;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, Math.round(tamanho));
    }

    public static void suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // ---------- textos ----------

    // mensagens longas quebram em várias linhas na caixa de diálogo
    public static String mensagem(String texto) {
        if (texto == null || texto.length() <= 60) {
            return texto;
        }
        return "<html><body style='width: 340px'>" + texto + "</body></html>";
    }

    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.BOLD, 13));
        l.setForeground(new Color(55, 65, 81));
        return l;
    }

    public static JLabel textoCinza(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONTE_NORMAL);
        l.setForeground(CINZA);
        return l;
    }

    // título grande + descrição no topo de cada página
    public static JPanel cabecalhoPagina(String titulo, String descricao) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.setFont(FONTE_TITULO);
        t.setForeground(TEXTO);
        p.add(t, BorderLayout.NORTH);
        p.add(textoCinza(descricao), BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(0, 2, 14, 0));
        return p;
    }

    // ---------- cartões ----------

    public static PainelArredondado cartao(String titulo, JComponent conteudo) {
        PainelArredondado c = new PainelArredondado();
        c.setLayout(new BorderLayout(0, 10));
        if (titulo != null) {
            JLabel t = new JLabel(titulo);
            t.setFont(FONTE_SUBTITULO);
            t.setForeground(TEXTO);
            c.add(t, BorderLayout.NORTH);
        }
        c.add(conteudo, BorderLayout.CENTER);
        return c;
    }

    public static JScrollPane rolagem(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(BorderFactory.createLineBorder(BORDA));
        s.getViewport().setBackground(BRANCO);
        barrasFinas(s, BRANCO);
        return s;
    }

    // troca as barras de rolagem do tema por barras finas e arredondadas
    public static void barrasFinas(JScrollPane s, Color fundo) {
        s.getVerticalScrollBar().setUI(new BarraRolagemUI(fundo));
        s.getHorizontalScrollBar().setUI(new BarraRolagemUI(fundo));
        s.getVerticalScrollBar().setPreferredSize(new java.awt.Dimension(10, 10));
        s.getHorizontalScrollBar().setPreferredSize(new java.awt.Dimension(10, 10));
        s.getVerticalScrollBar().setUnitIncrement(16);
        JPanel canto = new JPanel();
        canto.setBackground(CINZA_CLARO);
        s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
    }

    public static class BarraRolagemUI extends javax.swing.plaf.basic.BasicScrollBarUI {

        private final Color fundo;

        public BarraRolagemUI(Color fundo) {
            this.fundo = fundo;
        }

        private javax.swing.JButton botaoInvisivel() {
            javax.swing.JButton b = new javax.swing.JButton();
            b.setPreferredSize(new java.awt.Dimension(0, 0));
            b.setMinimumSize(new java.awt.Dimension(0, 0));
            b.setMaximumSize(new java.awt.Dimension(0, 0));
            return b;
        }

        @Override
        protected javax.swing.JButton createDecreaseButton(int orientacao) {
            return botaoInvisivel();
        }

        @Override
        protected javax.swing.JButton createIncreaseButton(int orientacao) {
            return botaoInvisivel();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            g.setColor(fundo);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            suavizar(g2);
            g2.setColor(isDragging ? new Color(156, 163, 175) : new Color(209, 213, 219));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    // tabela sem rolagem própria: mostra todas as linhas (a página inteira é que rola)
    public static JPanel tabelaCompleta(JTable tabela) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(BORDA));
        p.add(tabela.getTableHeader(), BorderLayout.NORTH);
        p.add(tabela, BorderLayout.CENTER);
        return p;
    }

    // painel que acompanha a largura da janela dentro de um JScrollPane
    public static class PaginaRolavel extends JPanel implements javax.swing.Scrollable {

        private static final long serialVersionUID = 1L;

        public PaginaRolavel() {
            setBackground(FUNDO);
        }

        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientacao, int direcao) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientacao, int direcao) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }

    // ---------- campos ----------

    public static void campo(JTextField campo) {
        campo.setFont(FONTE_NORMAL);
        campo.setForeground(TEXTO);
        campo.setBackground(BRANCO);
        campo.setBorder(new BordaArredondada(BORDA, 8, new Insets(7, 10, 7, 10)));
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                campo.setBorder(new BordaArredondada(PRINCIPAL, 8, new Insets(7, 10, 7, 10)));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                campo.setBorder(new BordaArredondada(BORDA, 8, new Insets(7, 10, 7, 10)));
            }
        });
    }

    public static class BordaArredondada extends AbstractBorder {

        private static final long serialVersionUID = 1L;
        private final Color cor;
        private final int raio;
        private final Insets espaco;

        public BordaArredondada(Color cor, int raio, Insets espaco) {
            this.cor = cor;
            this.raio = raio;
            this.espaco = espaco;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            suavizar(g2);
            g2.setColor(cor);
            g2.drawRoundRect(x, y, w - 1, h - 1, raio * 2, raio * 2);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return espaco;
        }
    }

    // ---------- tabelas ----------

    public static void configurarTabela(JTable tabela) {
        tabela.setRowHeight(34);
        tabela.setFont(FONTE_NORMAL);
        tabela.setShowGrid(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(new Color(241, 243, 245));
        tabela.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tabela.setSelectionBackground(VERDE_CLARO);
        tabela.setSelectionForeground(TEXTO);
        tabela.setFillsViewportHeight(true);
        tabela.setBackground(BRANCO);
        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setReorderingAllowed(false);
        cabecalho.setDefaultRenderer(new RendererCabecalho());
        cabecalho.setPreferredSize(new java.awt.Dimension(10, 36));
        tabela.setDefaultRenderer(Object.class, new RendererCelula());
    }

    public static class RendererCabecalho extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco,
                int linha, int coluna) {
            super.getTableCellRendererComponent(t, valor, false, false, linha, coluna);
            String texto = valor == null ? "" : valor.toString().toUpperCase();
            setFont(fonte(Font.BOLD, 11));
            // se o título não cabe na coluna, quebra em duas linhas
            int largura = t.getColumnModel().getColumn(coluna).getWidth() - 24;
            if (largura > 20 && getFontMetrics(getFont()).stringWidth(texto) > largura - 14) {
                setText("<html><div style='width:" + (largura - 6) + "px'>" + texto.replace("/", "/ ") + "</div></html>");
            } else {
                setText(texto);
            }
            setForeground(CINZA);
            setBackground(CINZA_CLARO);
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    // células: valores em R$ à direita, resto à esquerda
    public static class RendererCelula extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco,
                int linha, int coluna) {
            super.getTableCellRendererComponent(t, valor, sel, false, linha, coluna);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(FONTE_NORMAL);
            if (!sel) {
                setBackground(BRANCO);
                setForeground(TEXTO);
            }
            String texto = valor == null ? "" : valor.toString();
            setHorizontalAlignment(texto.startsWith("R$") ? RIGHT : LEFT);
            return this;
        }
    }
}
