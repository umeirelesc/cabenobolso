package cabenobolso.app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import cabenobolso.controle.PlanejamentoController;
import cabenobolso.modelo.Planejamento;
import cabenobolso.persistencia.ArquivoPersistencia;
import cabenobolso.visao.Estilo;
import cabenobolso.visao.JanelaPrincipal;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarVisual();
            PlanejamentoController controller = new PlanejamentoController(
                    new Planejamento("Novo planejamento"), new ArquivoPersistencia());
            new JanelaPrincipal(controller).setVisible(true);
        });
    }

    // usa o tema Nimbus (já vem no Java) com as cores do programa
    private static void configurarVisual() {
        try {
            UIManager.put("control", Estilo.FUNDO);
            UIManager.put("nimbusBase", Estilo.VERDE_ESCURO);
            UIManager.put("nimbusFocus", Estilo.PRINCIPAL);
            UIManager.put("nimbusSelectionBackground", Estilo.PRINCIPAL);
            UIManager.put("defaultFont", Estilo.FONTE_NORMAL);
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // se não conseguir, fica com o visual padrão do Swing
        }
    }
}
