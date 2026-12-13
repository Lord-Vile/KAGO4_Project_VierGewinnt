package my_project.model;

import java.io.IOException;

/** Integrationstest mit echten TCP-Verbindungen und einer festen Zeitgrenze. */
public final class Netztest {
    private static void pruefe(boolean ok, String fehler) {
        if (!ok) throw new AssertionError(fehler);
    }

    private static void erwarte(ClientVierGewinnt c, String soll) throws IOException {
        String ist = c.empfangen();
        pruefe(soll.equals(ist), "Erwartet " + soll + ", erhalten " + ist);
    }

    private static Spielstand beide(ClientVierGewinnt a, ClientVierGewinnt b) throws IOException {
        String zeile = a.empfangen();
        erwarte(b, zeile);
        return new Spielstand(zeile);
    }

    private static void testeFolge(String folge, char ergebnis) {
        Partie p = new Partie('B');
        for (int i = 0; i < folge.length(); i++) {
            pruefe(p.ziehen(i % 2 == 0 ? 'B' : 'R', folge.charAt(i) - '0') == null,
                    "Unzulässiger Zug in " + folge);
            if (i < folge.length() - 1) pruefe(!p.beendet(), "Vorzeitiges Ende");
        }
        pruefe(p.ergebnis() == ergebnis, "Falsches Ergebnis bei " + folge);
    }

    public static void main(String[] args) throws Exception {
        Thread zeitlimit = new Thread(() -> {
            try { Thread.sleep(15000); } catch (InterruptedException e) { return; }
            System.err.println("Zeitlimit überschritten");
            System.exit(2);
        });
        zeitlimit.setDaemon(true);
        zeitlimit.start();
        testeFolge("1212121", 'B');
        testeFolge("1727364", 'B');
        testeFolge("12234334744", 'B');
        testeFolge("76654554144", 'B');
        testeFolge("323617433352163566514644256451427511277277", 'U');
        System.out.println("Vier Gewinnrichtungen und Unentschieden OK");

        try (ServerVierGewinnt server = new ServerVierGewinnt(0)) {
            Thread dienst = new Thread(() -> {
                try { server.starten(); }
                catch (IOException e) { throw new AssertionError(e); }
            });
            dienst.start();
            int port = server.port();
            try (ClientVierGewinnt a = new ClientVierGewinnt("127.0.0.1", port)) {
                erwarte(a, "FARBE B");
                erwarte(a, "WARTE");
                a.ziehen(0, 1);
                erwarte(a, "FEHLER WARTE");
                try (ClientVierGewinnt b = new ClientVierGewinnt("127.0.0.1", port)) {
                    erwarte(b, "FARBE R");
                    Spielstand s = beide(a,b);
                    pruefe(s.amZug == 'B', "Startfarbe");
                    try (ClientVierGewinnt c = new ClientVierGewinnt("127.0.0.1", port)) {
                        erwarte(c, "BELEGT");
                        pruefe(c.empfangen() == null, "Dritter Platz blieb offen");
                    }
                    a.revanche(s.nummer);
                    erwarte(a,"FEHLER LAEUFT");
                    b.ziehen(s.nummer, 4);
                    erwarte(b,"FEHLER REIHENFOLGE");
                    a.ziehen(s.nummer, 8);
                    erwarte(a,"FEHLER SPALTE");
                    long ersterStand = s.nummer;
                    for (int i = 0; i < 6; i++) {
                        (i % 2 == 0 ? a : b).ziehen(s.nummer, 1);
                        s = beide(a,b);
                        pruefe(s.feld(0,5-i) == (i % 2 == 0 ? 'B' : 'R'), "Fallhöhe");
                    }
                    a.ziehen(s.nummer, 1);
                    erwarte(a, "FEHLER VOLL");
                    a.ziehen(ersterStand, 3);
                    erwarte(a, "FEHLER BEFEHL");
                    String ende = "27374";
                    for (int i = 0; i < ende.length() && s.ergebnis == '-'; i++) {
                        (i % 2 == 0 ? a : b).ziehen(s.nummer, ende.charAt(i) - '0');
                        s = beide(a,b);
                    }
                    pruefe(s.ergebnis == 'B' && s.amZug == '-', "Gewinn Blau");
                    b.ziehen(s.nummer, 5);
                    erwarte(b, "FEHLER ENDE");
                    a.revanche(s.nummer);
                    erwarte(a, "BEREIT");
                    erwarte(b, "REVANCHE");
                    b.revanche(s.nummer);
                    s = beide(a,b);
                    pruefe(s.amZug == 'R' && s.feld(0,5) == '.', "Revanche");
                    b.ziehen(s.nummer, 4);
                    pruefe(beide(a,b).feld(3,5) == 'R', "Rot beginnt");
                }
                erwarte(a, "GETRENNT");
                try (ClientVierGewinnt ersatz = new ClientVierGewinnt("127.0.0.1", port)) {
                    erwarte(ersatz,"FARBE R");
                    Spielstand neu = beide(a,ersatz);
                    pruefe(neu.feld(3,5) == '.' && neu.amZug == 'B', "Neuer Spieler");
                }
            }
        }
        System.out.println("TCP, Sitzplätze, Zugprüfung, Gleichstand der Anzeigen, Revanche und Ersatz OK");
    }
}
