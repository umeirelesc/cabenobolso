package cabenobolso.visao;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

// Painel branco com cantos arredondados e uma sombra leve (os "cartões" das telas)
public class PainelArredondado extends JPanel {

    private static final long serialVersionUID = 1L;

    private Color corFundo = Estilo.BRANCO;
    private Color corBorda = Estilo.BORDA;
    private final int raio = 14;

    public PainelArredondado() {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
    }

    public void setCores(Color fundo, Color borda) {
        this.corFundo = fundo;
        this.corBorda = borda;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Estilo.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        // sombra
        for (int i = 3; i >= 1; i--) {
            g2.setColor(new Color(0, 0, 0, 6 * (4 - i)));
            g2.fillRoundRect(0, i, w - 1, h - 1 - i + 1, raio + i, raio + i);
        }
        g2.setColor(corFundo);
        g2.fillRoundRect(0, 0, w - 1, h - 3, raio, raio);
        g2.setColor(corBorda);
        g2.drawRoundRect(0, 0, w - 1, h - 3, raio, raio);
        g2.dispose();
        super.paintComponent(g);
    }
}
