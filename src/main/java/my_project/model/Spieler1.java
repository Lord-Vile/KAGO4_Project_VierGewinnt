package my_project.model;

import KAGO_framework.model.InteractiveGraphicalObject;
import my_project.control.ProgramController;
import java.awt.event.MouseEvent;

/** Übersetzt einen Klick in eine Spaltennummer von 1 bis 7. */
public class Spieler1 extends InteractiveGraphicalObject {
    private final Viergewinnt brett;
    private final ProgramController spiel;

    public Spieler1(Viergewinnt brett, ProgramController spiel) {
        this.brett = brett;
        this.spiel = spiel;
    }

    @Override public void mousePressed(MouseEvent e) {
        if (e.getButton() != MouseEvent.BUTTON1) return;
        if (brett.istAktion(e.getX(), e.getY())) {
            spiel.aktion();
            return;
        }
        int nummer = brett.spalte(e.getX(), e.getY());
        if (nummer > 0) spiel.ziehen(nummer);
    }
}
