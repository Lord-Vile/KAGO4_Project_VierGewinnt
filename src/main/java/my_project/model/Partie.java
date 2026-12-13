package my_project.model;

import KAGO_framework.model.abitur.datenstrukturen.List;

/** Spalten von links nach rechts, Steine innerhalb der Spalte von unten nach oben. */
public final class Partie {
    static final int BREITE = 7, HOEHE = 6;
    private final List<List<Character>> feld = new List<>();
    private int zuege;
    private char dran;
    private char sieger = '-';

    public Partie(char beginn) {
        dran = beginn;
        for (int x = 0; x < BREITE; x++) feld.append(new List<>());
    }

    public char amZug() { return dran; }
    public char ergebnis() { return sieger; }
    public boolean beendet() { return sieger != '-'; }

    private List<Character> spalte(int x) {
        feld.toFirst();
        for (int i = 0; i < x; i++) feld.next();
        return feld.getContent();
    }

    private char stein(int x, int y) {
        if (x < 0 || x >= BREITE || y < 0 || y >= HOEHE) return '.';
        List<Character> s = spalte(x);
        s.toFirst();
        for (int i = 0; i < y && s.hasAccess(); i++) s.next();
        return s.hasAccess() ? s.getContent() : '.';
    }

    // Nur ein gültiger Zug ändert das Brett und die Zugreihenfolge.
    public String ziehen(char farbe, int nummer) {
        if (beendet()) return "ENDE";
        if (farbe != dran) return "REIHENFOLGE";
        int x = nummer - 1;
        if (x < 0 || x >= BREITE) return "SPALTE";
        List<Character> s = spalte(x);
        int y = 0;
        for (s.toFirst(); s.hasAccess(); s.next()) y++;
        if (y == HOEHE) return "VOLL";
        s.append(farbe);
        zuege++;
        if (vier(x,y,1,0) || vier(x,y,0,1) || vier(x,y,1,1) || vier(x,y,1,-1)) {
            sieger = farbe;
        } else if (zuege == BREITE * HOEHE) {
            sieger = 'U';
        }
        dran = beendet() ? '-' : (farbe == 'B' ? 'R' : 'B');
        return null;
    }

    private boolean vier(int x, int y, int dx, int dy) {
        return 1 + anzahl(x,y,dx,dy) + anzahl(x,y,-dx,-dy) >= 4;
    }

    private int anzahl(int x, int y, int dx, int dy) {
        int n = 0;
        while (stein(x += dx, y += dy) == dran) n++;
        return n;
    }

    public String brett() {
        String bild = "";
        for (int y = HOEHE - 1; y >= 0; y--) {
            for (int x = 0; x < BREITE; x++) bild += stein(x,y);
        }
        return bild;
    }
}
