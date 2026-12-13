package my_project.model;

/** Unveränderliche Momentaufnahme für die Darstellung im Client. */
public final class Spielstand {
    public final long nummer;
    public final char amZug, ergebnis;
    private final String brett;

    public Spielstand(Partie lokal) {
        nummer = 0;
        amZug = lokal.amZug();
        ergebnis = lokal.ergebnis();
        brett = lokal.brett();
    }

    public Spielstand(String nachricht) {
        int i = nachricht.indexOf(' ', 6);
        if (!nachricht.startsWith("STAND ") || i < 7 || nachricht.length() != i + 47
                || nachricht.charAt(i + 2) != ' ' || nachricht.charAt(i + 4) != ' ') {
            throw new IllegalArgumentException("Unbekanntes Format");
        }
        nummer = Long.parseLong(nachricht.substring(6, i));
        amZug = nachricht.charAt(i + 1);
        ergebnis = nachricht.charAt(i + 3);
        brett = nachricht.substring(i + 5);
        if ((ergebnis == '-' ? "BR".indexOf(amZug) < 0 : amZug != '-' || "BRU".indexOf(ergebnis) < 0)
                || !brett.matches("[BR.]{42}")) {
            throw new IllegalArgumentException("Ungültiger Spielstand");
        }
    }

    /** x = 0 links, y = 0 oben. Ein Punkt kennzeichnet ein leeres Feld. */
    public char feld(int x, int y) {
        if (x < 0 || x >= 7 || y < 0 || y >= 6) throw new IndexOutOfBoundsException();
        return brett.charAt(7 * y + x);
    }
}
