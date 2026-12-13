package my_project.model;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/** Ein Server betreut einen Tisch mit zwei Plätzen. */
public final class ServerVierGewinnt implements AutoCloseable {
    public static final int PORT = 5555;
    private final ServerSocket server;
    private Verbindung blau, rot;
    private Partie partie;
    private long stand;
    private boolean blauBereit, rotBereit;
    private char beginn = 'B';

    public ServerVierGewinnt(int port) throws IOException {
        server = new ServerSocket(port);
    }

    public int port() { return server.getLocalPort(); }

    public void starten() throws IOException {
        while (!server.isClosed()) {
            Socket socket;
            try {
                socket = server.accept();
            } catch (IOException e) {
                if (server.isClosed()) return;
                throw e;
            }
            try {
                socket.setKeepAlive(true);
                anmelden(new Verbindung(socket));
            } catch (IOException e) {
                socket.close();
            }
        }
    }

    private synchronized void anmelden(Verbindung v) {
        if (server.isClosed() || (blau != null && rot != null)) {
            sende(v, "BELEGT");
            v.close();
            return;
        }
        if (blau == null) blau = v;
        else rot = v;
        sende(v, blau == v ? "FARBE B" : "FARBE R");
        if (blau == null || rot == null) sende(v, "WARTE");
        else neuePartie('B');
        new Thread(() -> empfangen(v), "Spieler-" + (v == blau ? "Blau" : "Rot")).start();
    }

    private void empfangen(Verbindung v) {
        try (Verbindung kanal = v) {
            String zeile;
            while ((zeile = kanal.lesen()) != null) verarbeite(v, zeile);
        } catch (IOException e) {
            if (!server.isClosed()) System.out.println("Verbindung beendet.");
        } finally {
            abmelden(v);
        }
    }

    // Beide Lesethreads teilen genau eine Partie. Prüfung und Änderung sind atomar.
    private synchronized void verarbeite(Verbindung v, String zeile) {
        if (v != blau && v != rot) return;
        if (partie == null) {
            sende(v, "FEHLER WARTE");
            return;
        }
        if (zeile.equals("NEU " + stand)) {
            if (!partie.beendet()) {
                sende(v, "FEHLER LAEUFT");
                return;
            }
            if (blau == v) blauBereit = true;
            else rotBereit = true;
            if (blauBereit && rotBereit) neuePartie(beginn == 'B' ? 'R' : 'B');
            else {
                sende(v, "BEREIT");
                sende(v == blau ? rot : blau, "REVANCHE");
            }
            return;
        }
        String anfang = "ZUG " + stand + " ";
        if (!zeile.startsWith(anfang) || zeile.length() != anfang.length() + 1) {
            sende(v, "FEHLER BEFEHL");
            return;
        }
        int nummer = zeile.charAt(anfang.length()) - '0';
        String fehler = partie.ziehen(v == blau ? 'B' : 'R', nummer);
        if (fehler == null) verteileStand();
        else sende(v, "FEHLER " + fehler);
    }

    private void neuePartie(char farbe) {
        beginn = farbe;
        blauBereit = rotBereit = false;
        partie = new Partie(beginn);
        verteileStand();
    }

    private void verteileStand() {
        stand++;
        String nachricht = "STAND " + stand + " " + partie.amZug() + " "
                + partie.ergebnis() + " " + partie.brett();
        sende(blau, nachricht);
        sende(rot, nachricht);
    }

    private void sende(Verbindung v, String nachricht) {
        try { v.senden(nachricht); }
        catch (IOException e) { v.close(); } // Der Lesethread meldet diesen Platz ab.
    }

    private synchronized void abmelden(Verbindung v) {
        if (v == blau) blau = null;
        else if (v == rot) rot = null;
        else return;
        partie = null;
        Verbindung anderer = blau != null ? blau : rot;
        if (anderer != null && !server.isClosed()) sende(anderer, "GETRENNT");
    }

    @Override public synchronized void close() throws IOException {
        server.close();
        if (blau != null) blau.close();
        if (rot != null) rot.close();
    }

    public static void main(String[] args) {
        try (ServerVierGewinnt spiel = new ServerVierGewinnt(
                args.length == 0 ? PORT : Integer.parseInt(args[0]))) {
            System.out.println("Vier gewinnt wartet auf zwei Spieler an TCP-Port " + spiel.port());
            spiel.starten();
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Serverfehler: " + e.getMessage());
            System.exit(1);
        }
    }
}
