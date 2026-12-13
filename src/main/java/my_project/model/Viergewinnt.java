package my_project.model;

import KAGO_framework.model.GraphicalObject;
import KAGO_framework.model.abitur.datenstrukturen.List;
import KAGO_framework.view.DrawTool;
import java.awt.Color;
import java.awt.Font;

/** KAGO zeichnet die vom Spiel bestätigten Steine in einer eigenen Abiturliste. */
public class Viergewinnt extends GraphicalObject {
    private final List<Stein> steine = new List<>();
    private Spielstand stand;
    private String rolle = "";
    private String status = "";
    private String aktion;
    private String hinweis = "";
    private static final Color DUNKEL = new Color(23, 42, 68);

    public Viergewinnt(double x, double y) {
        this.x = x;
        this.y = y;
        width = height = 64;
    }

    public void rolle(String text) { rolle = text; }
    public void status(String text) { status = text; }
    public void hinweis(String text) { hinweis = text; }
    public void aktionAusblenden() { aktion = null; }
    public void neuVerbinden() { aktion = "Neu verbinden"; }

    public int spalte(int mx, int my) {
        if (mx < x || mx >= x + 7 * width || my < y - 28 || my >= y + 6 * height) return 0;
        return 1 + (int)((mx - x) / width);
    }

    public boolean istAktion(int mx, int my) {
        return aktion != null && mx >= x && mx < x + 160 && my >= 515 && my < 555;
    }

    public void anzeigen(Spielstand neu) {
        // Vor einer neuen Partie verschwinden die Steine der alten Runde.
        if (neu == null || (stand != null && stand.ergebnis != '-')) {
            for (steine.toFirst(); steine.hasAccess();) steine.remove();
            stand = null;
        }
        if (neu != null) {
            for (int j = 5; j >= 0; j--) {
                for (int i = 0; i < 7; i++) {
                    char farbe = neu.feld(i,j);
                    if (farbe != '.' && (stand == null || stand.feld(i,j) == '.')) {
                        steine.append(new Stein(x + (i + 0.5)*width, y + (j + 0.5)*height, farbe));
                    }
                }
            }
        }
        stand = neu;
        aktion = stand != null && stand.ergebnis != '-' ? "Revanche" : null;
        if (stand == null) return;
        if (stand.ergebnis == 'U') status("Unentschieden!");
        else if (stand.ergebnis != '-') status(stand.ergebnis == 'B' ? "Blau gewinnt!" : "Rot gewinnt!");
        else status(stand.amZug == 'B' ? "Blau ist am Zug." : "Rot ist am Zug.");
    }

    @Override public void update(double dt) {
        for (steine.toFirst(); steine.hasAccess(); steine.next()) steine.getContent().update(dt);
    }

    @Override public void draw(DrawTool d) {
        d.setCurrentColor(new Color(246, 248, 252));
        d.drawFilledRectangle(0, 0, 600, 630);
        d.setCurrentColor(DUNKEL);
        d.formatText("SansSerif", Font.BOLD, 25);
        d.drawText(x, 38, "Vier gewinnt");
        d.formatText("SansSerif", Font.PLAIN, 16);
        d.drawText(x + 252, 37, rolle);
        d.drawFilledRectangle(x, y, 7*width, 6*height);
        for (int i = 0; i < 7; i++) {
            double mitte = x + (i + 0.5)*width;
            d.setCurrentColor(DUNKEL);
            d.drawText(mitte - 5, y - 10, Integer.toString(i+1));
            d.setCurrentColor(Color.WHITE);
            for (int j = 0; j < 6; j++) d.drawFilledCircle(mitte, y + (j + 0.5)*height, 25);
        }
        for (steine.toFirst(); steine.hasAccess(); steine.next()) steine.getContent().draw(d);
        d.setCurrentColor(DUNKEL);
        d.formatText("SansSerif", Font.BOLD, 16);
        d.drawText(x, 496, status);
        if (aktion != null) {
            d.drawFilledRectangle(x, 515, 160, 40);
            d.setCurrentColor(Color.WHITE);
            d.drawText(x + 16, 541, aktion);
        }
        d.setCurrentColor(DUNKEL);
        d.formatText("SansSerif", Font.PLAIN, 14);
        d.drawText(x, aktion == null ? 532 : 577, hinweis);
    }
}
