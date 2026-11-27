package cabenobolso.visao;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.Icon;

// Ícones simples desenhados com Graphics2D (assim não precisa de imagens externas)
public class Icone implements Icon {

    public enum Tipo {
        PESSOAS, DESPESAS, RESUMO, SIMULADOR, ABRIR, SALVAR, AJUDA
    }

    private final Tipo tipo;
    private final Color cor;
    private final int tamanho = 18;

    public Icone(Tipo tipo, Color cor) {
        this.tipo = tipo;
        this.cor = cor;
    }

    @Override
    public int getIconWidth() {
        return tamanho;
    }

    @Override
    public int getIconHeight() {
        return tamanho;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Estilo.suavizar(g2);
        g2.translate(x, y);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case PESSOAS:
                g2.drawOval(3, 2, 6, 6);
                g2.drawArc(0, 10, 12, 10, 0, 180);
                g2.drawOval(11, 4, 5, 5);
                g2.drawArc(10, 11, 8, 8, 0, 150);
                break;
            case DESPESAS:
                g2.drawRoundRect(3, 1, 12, 16, 3, 3);
                g2.drawLine(6, 6, 12, 6);
                g2.drawLine(6, 9, 12, 9);
                g2.drawLine(6, 12, 10, 12);
                break;
            case RESUMO:
                g2.drawLine(2, 16, 16, 16);
                g2.fillRoundRect(3, 9, 3, 6, 2, 2);
                g2.fillRoundRect(8, 4, 3, 11, 2, 2);
                g2.fillRoundRect(13, 7, 3, 8, 2, 2);
                break;
            case SIMULADOR:
                g2.drawLine(2, 5, 16, 5);
                g2.drawLine(2, 13, 16, 13);
                g2.fillOval(9, 2, 6, 6);
                g2.fillOval(3, 10, 6, 6);
                break;
            case ABRIR:
                g2.drawRoundRect(1, 5, 16, 11, 3, 3);
                g2.drawLine(1, 7, 1, 3);
                g2.drawLine(1, 3, 7, 3);
                g2.drawLine(7, 3, 9, 5);
                break;
            case SALVAR:
                g2.drawRoundRect(2, 2, 14, 14, 3, 3);
                g2.drawRect(5, 2, 8, 5);
                g2.drawRoundRect(5, 10, 8, 6, 2, 2);
                break;
            default: // AJUDA
                g2.drawOval(1, 1, 16, 16);
                g2.drawArc(6, 4, 6, 6, -90, 270);
                g2.drawLine(9, 10, 9, 11);
                g2.fillOval(8, 13, 2, 2);
                break;
        }
        g2.dispose();
    }
}
