package cabenobolso.visao;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;

import cabenobolso.controle.PlanejamentoController;
import cabenobolso.persistencia.PersistenciaException;

/*
 * Janela principal: menu lateral à esquerda e as páginas à direita (CardLayout).
 * Cada página é um painel separado (PainelParticipantes, PainelDespesas...).
 */
public class JanelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String[] PAGINAS = { "Participantes", "Despesas", "Resumo", "Simulador" };

    private final PlanejamentoController controller;
    private final PainelParticipantes painelParticipantes;
    private final PainelDespesas painelDespesas;
    private final PainelResumo painelResumo;
    private final PainelSimulador painelSimulador;

    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final Botao[] botoesMenu = new Botao[PAGINAS.length];
    private final JLabel lblPlanejamento = new JLabel();
    private final JFileChooser seletor = new JFileChooser(new File("."));

    public JanelaPrincipal(PlanejamentoController controller) {
        super("Cabe no Bolso");
        this.controller = controller;

        painelParticipantes = new PainelParticipantes(controller);
        painelDespesas = new PainelDespesas(controller);
        painelResumo = new PainelResumo(controller);
        painelSimulador = new PainelSimulador(controller);

        conteudo.add(painelParticipantes, PAGINAS[0]);
        conteudo.add(painelDespesas, PAGINAS[1]);
        conteudo.add(painelResumo, PAGINAS[2]);
        conteudo.add(painelSimulador, PAGINAS[3]);

        setLayout(new BorderLayout());
        add(montarMenuLateral(), BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);
        setJMenuBar(montarMenu());
        seletor.setFileFilter(new FileNameExtensionFilter("Planejamento (*.dat)", "dat"));

        // sempre que o modelo mudar, todas as páginas são redesenhadas
        controller.adicionarOuvinte(this::atualizarTudo);
        atualizarTudo();
        mostrarPagina(0);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
    }

    public void mostrarPagina(int indice) {
        cartoes.show(conteudo, PAGINAS[indice]);
        for (int i = 0; i < botoesMenu.length; i++) {
            botoesMenu[i].setSelecionado(i == indice);
        }
    }

    public JPanel getPagina(int indice) {
        return (JPanel) conteudo.getComponent(indice);
    }

    // ---------- menu lateral ----------

    private JPanel montarMenuLateral() {
        JPanel lateral = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                // fundo em degradê verde
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(22, 101, 52), 0, getHeight(), Estilo.VERDE_ESCURO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        lateral.setPreferredSize(new Dimension(232, 10));
        lateral.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        // logotipo
        JPanel logo = new JPanel(new BorderLayout(12, 0));
        logo.setOpaque(false);
        JPanel marca = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Estilo.suavizar(g2);
                g2.setColor(new Color(134, 239, 172));
                g2.fillRoundRect(0, 0, 42, 42, 14, 14);
                g2.setColor(Estilo.VERDE_ESCURO);
                g2.setFont(Estilo.fonte(Font.BOLD, 16));
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString("R$", (42 - fm.stringWidth("R$")) / 2, 27);
                g2.dispose();
            }
        };
        marca.setOpaque(false);
        marca.setPreferredSize(new Dimension(42, 42));
        JLabel nome = new JLabel("<html><b style='font-size:15px'>Cabe no Bolso</b><br>"
                + "<span style='font-size:10px'>Despesas compartilhadas</span></html>");
        nome.setFont(Estilo.fonte(Font.PLAIN, 13));
        nome.setForeground(Color.WHITE);
        logo.add(marca, BorderLayout.WEST);
        logo.add(nome, BorderLayout.CENTER);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 6, 26, 0));

        // navegação
        JPanel navegacao = new JPanel();
        navegacao.setOpaque(false);
        navegacao.setLayout(new BoxLayout(navegacao, BoxLayout.Y_AXIS));
        JLabel secao = new JLabel("MENU");
        secao.setFont(Estilo.fonte(Font.BOLD, 11));
        secao.setForeground(new Color(167, 207, 180));
        secao.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 0));
        navegacao.add(secao);
        Icone.Tipo[] icones = { Icone.Tipo.PESSOAS, Icone.Tipo.DESPESAS, Icone.Tipo.RESUMO, Icone.Tipo.SIMULADOR };
        for (int i = 0; i < PAGINAS.length; i++) {
            final int indice = i;
            Botao b = new Botao(PAGINAS[i], Botao.Tipo.MENU, new Icone(icones[i], Color.WHITE));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.addActionListener(e -> mostrarPagina(indice));
            botoesMenu[i] = b;
            navegacao.add(b);
            navegacao.add(javax.swing.Box.createVerticalStrut(4));
        }

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(logo, BorderLayout.NORTH);
        topo.add(navegacao, BorderLayout.CENTER);
        lateral.add(topo, BorderLayout.NORTH);

        // rodapé: planejamento atual + abrir/salvar
        JPanel rodape = new JPanel(new BorderLayout(0, 10));
        rodape.setOpaque(false);
        JLabel atual = new JLabel("PLANEJAMENTO ATUAL");
        atual.setFont(Estilo.fonte(Font.BOLD, 11));
        atual.setForeground(new Color(167, 207, 180));
        lblPlanejamento.setFont(Estilo.fonte(Font.BOLD, 13));
        lblPlanejamento.setForeground(Color.WHITE);
        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.setOpaque(false);
        textos.add(atual, BorderLayout.NORTH);
        textos.add(lblPlanejamento, BorderLayout.CENTER);
        textos.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));

        JPanel botoes = new JPanel(new GridLayout(2, 1, 0, 4));
        botoes.setOpaque(false);
        Botao btnAbrir = new Botao("Abrir arquivo", Botao.Tipo.MENU, new Icone(Icone.Tipo.ABRIR, Color.WHITE));
        Botao btnSalvar = new Botao("Salvar", Botao.Tipo.MENU, new Icone(Icone.Tipo.SALVAR, Color.WHITE));
        btnAbrir.addActionListener(e -> abrir());
        btnSalvar.addActionListener(e -> salvar());
        botoes.add(btnAbrir);
        botoes.add(btnSalvar);

        rodape.add(textos, BorderLayout.NORTH);
        rodape.add(botoes, BorderLayout.CENTER);
        lateral.add(rodape, BorderLayout.SOUTH);
        return lateral;
    }

    // ---------- menu de cima ----------

    private JMenuBar montarMenu() {
        JMenuBar barra = new JMenuBar() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Estilo.BRANCO);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Estilo.BORDA);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        barra.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        JMenu menuArquivo = new JMenu("Arquivo");

        JMenuItem itemNovo = new JMenuItem("Novo planejamento");
        JMenuItem itemAbrir = new JMenuItem("Abrir...");
        JMenuItem itemSalvar = new JMenuItem("Salvar...");
        JMenuItem itemExemplo = new JMenuItem("Carregar exemplo (Ana, Bruno e Carla)");
        JMenuItem itemCenario = new JMenuItem("Carregar cenário da equipe (jantar no Esttaleiro)");
        JMenuItem itemSair = new JMenuItem("Sair");

        itemAbrir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        itemSalvar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));

        itemNovo.addActionListener(e -> novo());
        itemAbrir.addActionListener(e -> abrir());
        itemSalvar.addActionListener(e -> salvar());
        itemExemplo.addActionListener(e -> controller.carregarCasoReferencia());
        itemCenario.addActionListener(e -> controller.carregarCenarioEquipe());
        itemSair.addActionListener(e -> dispose());

        menuArquivo.add(itemNovo);
        menuArquivo.add(itemAbrir);
        menuArquivo.add(itemSalvar);
        menuArquivo.addSeparator();
        menuArquivo.add(itemExemplo);
        menuArquivo.add(itemCenario);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);
        barra.add(menuArquivo);

        JMenu menuAjuda = new JMenu("Ajuda");
        JMenuItem itemComoUsar = new JMenuItem("Como usar");
        itemComoUsar.addActionListener(e -> mostrarAjuda());
        menuAjuda.add(itemComoUsar);
        barra.add(menuAjuda);
        return barra;
    }

    private void mostrarAjuda() {
        String texto = "<html><body style='width: 400px'>"
                + "<h3>Como usar o Cabe no Bolso</h3>"
                + "<p><b>Quer só ver funcionando?</b> Vá em <i>Arquivo &gt; Carregar exemplo</i>.</p><br>"
                + "<p><b>1. Participantes:</b> digite código, nome e orçamento e clique em Cadastrar.</p><br>"
                + "<p><b>2. Despesas:</b> digite a descrição e o valor, escolha o tipo e marque quem participa.<br>"
                + "&nbsp;&nbsp;- <b>Fixa:</b> o valor é dividido entre os marcados.<br>"
                + "&nbsp;&nbsp;- <b>Por pessoa:</b> cada marcado paga o valor inteiro.</p><br>"
                + "<p><b>3. Resumo:</b> mostra quanto cada um vai gastar. Quem passou do orçamento aparece em vermelho.</p><br>"
                + "<p><b>4. Simulador:</b> marque despesas como opcionais e veja quais tirar para todo mundo caber no orçamento.</p><br>"
                + "<p>Para editar ou excluir, clique na linha da tabela primeiro.<br>"
                + "Para guardar o planejamento, use <i>Salvar</i> no menu lateral.</p>"
                + "</body></html>";
        JOptionPane.showMessageDialog(this, texto, "Como usar", JOptionPane.INFORMATION_MESSAGE);
    }

    private void novo() {
        String nome = JOptionPane.showInputDialog(this, "Nome do planejamento:", "Novo planejamento",
                JOptionPane.QUESTION_MESSAGE);
        if (nome != null) {
            controller.novoPlanejamento(nome);
        }
    }

    private void abrir() {
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            controller.carregar(seletor.getSelectedFile());
            JOptionPane.showMessageDialog(this, "Planejamento carregado.");
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage() + "\nO planejamento atual foi mantido.",
                    "Erro ao abrir", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvar() {
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arquivo = seletor.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".dat")) {
            arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".dat");
        }
        if (arquivo.exists()) {
            int resp = JOptionPane.showConfirmDialog(this, "O arquivo " + arquivo.getName()
                    + " já existe. Deseja substituí-lo?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (resp != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            controller.salvar(arquivo);
            JOptionPane.showMessageDialog(this, "Planejamento salvo em " + arquivo.getName());
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTudo() {
        String nome = controller.getPlanejamento().getNome();
        setTitle("Cabe no Bolso - " + nome);
        lblPlanejamento.setText("<html>" + nome + "</html>");
        painelParticipantes.atualizar();
        painelDespesas.atualizar();
        painelResumo.atualizar();
        painelSimulador.atualizar();
    }
}
