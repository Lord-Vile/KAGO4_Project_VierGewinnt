package my_project.control;

import KAGO_framework.control.ViewController;
import my_project.model.*;

/** KAGO-Einstieg und Steuerung des Spiels an einem Rechner. */
public class ProgramController {
    private final ViewController viewController;
    private final Viergewinnt brett = new Viergewinnt(70, 80);
    private ClientVierGewinnt client;
    private Partie lokal;
    private char beginn = 'B';

    public ProgramController(ViewController viewController) {
        this.viewController = viewController;
    }

    public void startProgram() {
        viewController.draw(brett);
        viewController.register(new Spieler1(brett, this));
        client = ClientVierGewinnt.fuerFenster(viewController.getDrawFrame(), brett);
        if (client == null) {
            brett.rolle("Zwei an einem Rechner");
            neuePartie();
        }
    }

    public void updateProgram(double dt) {
        if (client != null) client.aktualisieren();
    }

    public void ziehen(int spalte) {
        if (client != null) {
            client.ziehen(spalte);
            return;
        }
        if (lokal.beendet()) return;
        String fehler = lokal.ziehen(lokal.amZug(), spalte);
        if (fehler == null) brett.anzeigen(new Spielstand(lokal));
        else if (fehler.equals("VOLL")) brett.status("Diese Spalte ist voll. Wähle eine andere.");
    }

    public void aktion() {
        if (client != null) {
            client.aktion();
        } else if (lokal.beendet()) {
            beginn = beginn == 'B' ? 'R' : 'B';
            neuePartie();
        }
    }

    private void neuePartie() {
        lokal = new Partie(beginn);
        brett.anzeigen(new Spielstand(lokal));
    }
}
