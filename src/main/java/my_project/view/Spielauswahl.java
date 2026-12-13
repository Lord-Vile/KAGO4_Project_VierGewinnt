package my_project.view;

import my_project.model.ClientVierGewinnt;
import KAGO_framework.control.MainController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Einstieg für einen gemeinsamen Rechner oder zwei Rechner im LAN. */
public final class Spielauswahl {
    private static final Color TINTE = new Color(23, 42, 68);
    private final JFrame fenster = new JFrame("Vier gewinnt");
    private final JPanel inhalt = new JPanel();
    private final JTextField adresse = new JTextField("localhost");

    public void anzeigen() {
        fenster.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        inhalt.setLayout(new BoxLayout(inhalt, BoxLayout.Y_AXIS));
        inhalt.setBackground(new Color(246, 248, 252));
        inhalt.setBorder(new EmptyBorder(26, 30, 28, 30));
        text("Vier gewinnt", 30, Font.BOLD);
        text("Spiele zu zweit im selben Netzwerk.", 15, Font.PLAIN);
        abstand(20);
        knopf("Spiel hosten", new Color(32, 99, 215), () -> {
            if (ClientVierGewinnt.hosten()) fenster.dispose();
        });
        abstand(22);
        text("Adresse des Gastgebers", 14, Font.BOLD);
        abstand(6);
        adresse.setAlignmentX(Component.LEFT_ALIGNMENT);
        adresse.setFont(new Font("SansSerif", Font.PLAIN, 16));
        adresse.setMargin(new Insets(6, 10, 6, 10));
        adresse.setMaximumSize(new Dimension(340, 40));
        adresse.addActionListener(e -> beitreten());
        inhalt.add(adresse);
        abstand(8);
        knopf("Spiel beitreten", TINTE, this::beitreten);
        abstand(22);
        knopf("Lokal zu zweit spielen", Color.WHITE, () -> {
            MainController.startFramework();
            fenster.dispose();
        });
        fenster.setContentPane(inhalt);
        fenster.pack();
        fenster.setResizable(false);
        fenster.setLocationRelativeTo(null);
        fenster.setVisible(true);
        adresse.selectAll();
    }

    private void beitreten() {
        if (ClientVierGewinnt.beitreten(adresse.getText())) fenster.dispose();
    }

    private void knopf(String titel, Color farbe, Runnable aktion) {
        JButton knopf = new JButton(titel);
        knopf.setFont(new Font("SansSerif", Font.BOLD, 15));
        knopf.setBackground(farbe);
        knopf.setForeground(farbe.equals(Color.WHITE) ? TINTE : Color.WHITE);
        knopf.setPreferredSize(new Dimension(340, 44));
        knopf.setMaximumSize(knopf.getPreferredSize());
        knopf.setAlignmentX(Component.LEFT_ALIGNMENT);
        knopf.addActionListener(e -> aktion.run());
        inhalt.add(knopf);
    }

    private void text(String titel, int groesse, int stil) {
        JLabel label = new JLabel(titel);
        label.setForeground(TINTE);
        label.setFont(new Font("SansSerif", stil, groesse));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        inhalt.add(label);
    }

    private void abstand(int hoehe) { inhalt.add(Box.createVerticalStrut(hoehe)); }
}
