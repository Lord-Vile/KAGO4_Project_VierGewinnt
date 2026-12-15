package my_project.control;

import KAGO_framework.control.ViewController;
import KAGO_framework.model.abitur.datenstrukturen.Queue;
import my_project.Config;
import my_project.model.*;

/**
 * Ein Objekt der Klasse ProgramController dient dazu das Programm zu steuern.
 * Hinweise:
 * - Der Konstruktor sollte nicht geändert werden.
 * - Sowohl die startProgram()- als auch die updateProgram(...)-Methoden müssen vorhanden sein und ihre Signatur sollte
 *   nicht geändert werden
 * - Zusätzliche Methoden sind natürlich gar kein Problem
 */
public class ProgramController {

    //Attribute


    // Referenzen
    private final ViewController viewController;  // diese Referenz soll auf ein Objekt der Klasse viewController zeigen. Über dieses Objekt wird das Fenster gesteuert.
// deklariert eine Referenz für ein Objekt der Klasse House

    /**
     * Konstruktor
     * Dieser legt das Objekt der Klasse ProgramController an, das den Programmfluss steuert.
     * Damit der ProgramController auf das Fenster zugreifen kann, benötigt er eine Referenz auf das Objekt
     * der Klasse viewController. Diese wird als Parameter übergeben.
     * @param viewController das viewController-Objekt des Programms
     */
    public ProgramController(ViewController viewController){
        this.viewController = viewController;
    }


    private Viergewinnt vierGewinnt;
    private Spieler1 spieler;
    private Config config;
    private final Queue<Stein> steine = new Queue<Stein>();
    /**
     * Diese Methode wird genau ein mal nach Programmstart aufgerufen. Hier sollte also alles geregelt werden,
     * was zu diesem Zeipunkt passieren muss.
     */
    public void startProgram() {
        // Erstelle ein Objekt der Klasse House und initialisiere damit die Referenz house1
        // Teile dem ViewController-Objekt mit, dass das House-Objekt gezeichnet werden soll
        this.config = new Config();
        this.vierGewinnt = new Viergewinnt((config.getWindowWidth() - 415)/2, 62);
        this.spieler = new Spieler1(vierGewinnt);
        spieler.setClient(ClientVierGewinnt.auswaehlen());

        viewController.draw(vierGewinnt);
        viewController.register(vierGewinnt);

        viewController.draw(spieler);
        viewController.register(spieler);

    }

    /**
     * Diese Methode wird vom ViewController-Objekt automatisch mit jedem Frame aufgerufen (ca. 60mal pro Sekunde)
     * @param dt Zeit seit letztem Frame in Sekunden
     */

    public void updateProgram(double dt){
        if (spieler.getNeustart()){
            // Auch Steine entfernen, die gerade noch fallen.
            while (!steine.isEmpty()){
                viewController.removeDrawable(steine.front());
                steine.dequeue();
            }
            spieler.neueRunde();
            return;
        }
        if (spieler.getPlayed()) {
            System.out.println(spieler.getX());
            System.out.println(spieler.getWidth());
            System.out.println(spieler.getSpalte());
            Stein neuerStein = new Stein(vierGewinnt.getX() + spieler.getSpalte() * vierGewinnt.getWidth() + vierGewinnt.getWidth()/2, 30, spieler.getPlayer1Turn(), this.vierGewinnt, this.spieler);
            // KAGO zeichnet der Reihe nach. Das Brett muss vor allen Steinen liegen.
            viewController.removeDrawable(vierGewinnt);
            steine.enqueue(neuerStein);
            viewController.draw(neuerStein);
            viewController.draw(vierGewinnt);
            spieler.setPlayed(false);
            spieler.spielerWechseln();
        }
    }
}
