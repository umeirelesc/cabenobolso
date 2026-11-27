package cabenobolso.visao;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;

// Botão arredondado desenhado à mão, com cor de destaque e efeito ao passar o mouse
public class Botao extends JButton {

    private static final long serialVersionUID = 1L;

    public enum Tipo {
        PRIMARIO, PERIGO, SECUNDARIO, MENU
    }

    private final Tipo tipo;
    private boolean mouseEmCima = false;
    private boolean selecionado = false; // usado nos itens do menu lateral

    public Botao(String texto, Tipo tipo) {
        this(texto, tipo, null);
    }

    public Botao(String texto, Tipo tipo, Icon icone) {
        super(texto, icone);
        this.tipo = tipo;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIconTextGap(12);

        if (tipo == Tipo.MENU) {
            setFont(Estilo.fonte(java.awt.Font.BOLD, 14));
            setForeground(new Color(220, 237, 225));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 14));
        } else {
            setFont(Estilo.fonte(java.awt.Font.BOLD, 13));
            setForeground(tipo == Tipo.SECUNDARIO ? Estilo.TEXTO : Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseEmCima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseEmCima = false;
                repaint();
            }
        });
    }

    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
        setForeground(selecionado ? Color.WHITE : new Color(220, 237, 225));
        repaint();
    }

    private Color corDeFundo() {
        switch (tipo) {
            case PRIMARIO:
                return mouseEmCima ? Estilo.PRINCIPAL_HOVER : Estilo.PRINCIPAL;
            case PERIGO:
                return mouseEmCima ? new Color(185, 28, 28) : Estilo.VERMELHO;
            case SECUNDARIO:
                return mouseEmCima ? new Color(229, 231, 235) : new Color(243, 244, 246);
            default: // MENU
                if (selecionado) {
                    return new Color(255, 255, 255, 38);
                }
                return mouseEmCima ? new Color(255, 255, 255, 18) : new Color(0, 0, 0, 0);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Estilo.suavizar(g2);
        g2.setColor(corDeFundo());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (tipo == Tipo.SECUNDARIO) {
            g2.setColor(Estilo.BORDA);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        if (tipo == Tipo.MENU && selecionado) {
            g2.setColor(new Color(134, 239, 172));
            g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
