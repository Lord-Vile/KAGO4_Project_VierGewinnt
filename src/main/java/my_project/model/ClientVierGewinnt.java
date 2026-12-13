package my_project.model;

import KAGO_framework.control.MainController;
import KAGO_framework.model.abitur.datenstrukturen.Queue;
import my_project.view.Spielauswahl;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;

/** Steuert eine Netzwerkpartie. Das Brett zeigt ausschließlich bestätigte Züge. */
public final class ClientVierGewinnt implements AutoCloseable {
    // KAGO erstellt den ProgramController erst nach dem Aufruf von startFramework().
    private static final Queue<ClientVierGewinnt> wartendeFenster = new Queue<>();
    private final Queue<String> eingang = new Queue<>();
    private volatile Socket socket;
    private InetSocketAddress ziel;
    private ServerVierGewinnt eigenerServer;
    private String adresse;
    private boolean getrennt;
    private Verbindung verbindung;
    private Viergewinnt brett;
    private Spielstand stand;
    private char farbe;
    private boolean gesperrt = true;
    private boolean revancheGesendet;

    public static void main(String[] args) {
        if (args.length == 0) {
            SwingUtilities.invokeLater(() -> new Spielauswahl().anzeigen());
        } else if (args[0].equals("--lokal")) {
            MainController.startFramework();
        } else if (args[0].equals("--host")) {
            hosten();
        } else {
            beitreten(args[0] + (args.length > 1 ? ":" + args[1] : ""));
        }
    }

    public static boolean hosten() {
        try {
            ServerVierGewinnt server = new ServerVierGewinnt(ServerVierGewinnt.PORT);
            ClientVierGewinnt client = new ClientVierGewinnt(
                    new InetSocketAddress("127.0.0.1", server.port()));
            client.eigenerServer = server;
            client.fensterStarten();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Port " + ServerVierGewinnt.PORT
                    + " ist nicht verfügbar. Läuft schon ein Spiel? Dann wähle „Spiel beitreten“.");
            return false;
        }
    }

    public static boolean beitreten(String eingabe) {
        InetSocketAddress ziel = zielLesen(eingabe);
        if (ziel == null) return false;
        new ClientVierGewinnt(ziel).fensterStarten();
        return true;
    }

    private static InetSocketAddress zielLesen(String eingabe) {
        if (eingabe == null) return null;
        String host = eingabe.trim();
        int port = ServerVierGewinnt.PORT;
        try {
            int trenner = host.indexOf(':');
            if (trenner >= 0 && trenner == host.lastIndexOf(':')) {
                port = Integer.parseInt(host.substring(trenner + 1));
                host = host.substring(0, trenner).trim();
            }
            if (host.isEmpty() || port < 1 || port > 65535) throw new NumberFormatException();
            return InetSocketAddress.createUnresolved(host, port);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Adresse eingeben, z. B. localhost oder 192.168.1.5:5555.");
            return null;
        }
    }

    private void fensterStarten() {
        synchronized (wartendeFenster) {
            wartendeFenster.enqueue(this);
            MainController.startFramework();
        }
    }

    /** Ohne vorgemerkten Client startet KAGO eine lokale Partie. */
    public static ClientVierGewinnt fuerFenster(Window fenster, Viergewinnt brett) {
        ClientVierGewinnt client;
        synchronized (wartendeFenster) {
            if (wartendeFenster.isEmpty()) return null;
            client = wartendeFenster.front();
            wartendeFenster.dequeue();
        }
        client.brett = brett;
        fenster.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { client.close(); }
        });
        client.empfangStarten();
        return client;
    }

    private void empfangStarten() {
        getrennt = false;
        brett.anzeigen(null);
        brett.status("Verbinde mit dem Server ...");
        socket = new Socket();
        new Thread(this::empfangsschleife, "Netzempfang").start();
    }

    /** Direkter Zugang ohne KAGO-Fenster, etwa für den Netztest. */
    public ClientVierGewinnt(String host, int port) throws IOException {
        this(InetSocketAddress.createUnresolved(host, port));
        socket = new Socket();
        verbinden();
    }

    private ClientVierGewinnt(InetSocketAddress ziel) {
        this.ziel = ziel;
    }

    private void verbinden() throws IOException {
        try {
            socket.connect(new InetSocketAddress(ziel.getHostString(), ziel.getPort()), 5000);
            verbindung = new Verbindung(socket);
        } catch (IOException | RuntimeException e) {
            close();
            throw e;
        }
    }

    public String empfangen() throws IOException { return verbindung.lesen(); }

    public void ziehen(long nummer, int spalte) throws IOException {
        verbindung.senden("ZUG " + nummer + " " + spalte);
    }

    public void revanche(long nummer) throws IOException {
        verbindung.senden("NEU " + nummer);
    }

    @Override public void close() {
        try { socket.close(); } catch (IOException ignored) { }
        if (eigenerServer != null) {
            try { eigenerServer.close(); } catch (IOException ignored) { }
        }
    }

    private static String lanAdresse() {
        try {
            return NetworkInterface.networkInterfaces()
                    .flatMap(NetworkInterface::inetAddresses)
                    .filter(ip -> ip instanceof Inet4Address && ip.isSiteLocalAddress())
                    .map(InetAddress::getHostAddress)
                    .reduce((a,b) -> a + "   " + b).orElse("localhost");
        } catch (IOException e) {
            return "localhost";
        }
    }

    private void empfangsschleife() {
        try {
            verbinden();
            if (eigenerServer != null) {
                // Die lokale Verbindung steht zuerst in der Warteschlange.
                new Thread(() -> {
                    try { eigenerServer.starten(); }
                    catch (IOException e) { close(); }
                }, "Spielserver").start();
                adresse = lanAdresse();
            }
            String zeile;
            while ((zeile = empfangen()) != null) {
                melden(zeile);
                if (zeile.equals("BELEGT")) return;
            }
        } catch (IOException e) {
            // Der gemeinsame Abbruchpfad meldet den Verbindungsverlust an KAGO.
        } finally {
            close();
        }
        melden("OFFLINE");
    }

    private void melden(String zeile) {
        synchronized (eingang) { eingang.enqueue(zeile); }
    }

    /** Nur der KAGO-Thread verändert den angezeigten Spielstand. */
    public void aktualisieren() {
        String zeile;
        synchronized (eingang) {
            if (eingang.isEmpty()) return;
            zeile = eingang.front();
            eingang.dequeue();
        }
        if (zeile.startsWith("STAND ")) {
            try {
                stand = new Spielstand(zeile);
                gesperrt = stand.amZug != farbe;
                revancheGesendet = false;
                brett.anzeigen(stand);
            } catch (IllegalArgumentException ex) {
                close();
                stoppen("Fehlerhafter Spielstand.");
            }
        } else if (zeile.startsWith("FEHLER ")) {
            gesperrt = stand == null || stand.amZug != farbe;
            brett.status(zeile.equals("FEHLER VOLL") ? "Spalte voll." : "Der Zug wurde abgelehnt.");
        } else switch (zeile) {
            case "FARBE B": case "FARBE R":
                farbe = zeile.charAt(6);
                brett.rolle(farbe == 'B' ? "Du spielst Blau" : "Du spielst Rot");
                if (eigenerServer != null) brett.hinweis("Server-IP: " + adresse);
                break;
            case "WARTE": case "GETRENNT":
                brett.anzeigen(null);
                stoppen(zeile.equals("WARTE") ? "Warte auf den zweiten Spieler ..."
                        : "Gegner getrennt. Warte auf Ersatz ...");
                break;
            case "BELEGT": offline("Beide Plätze sind belegt."); break;
            case "OFFLINE": offline("Keine Verbindung zum Server."); break;
            case "BEREIT": brett.status("Warte auf die Zusage des Gegners ..."); break;
            case "REVANCHE": brett.status("Dein Gegner möchte eine Revanche."); break;
        }
    }

    private void offline(String text) {
        stoppen(text);
        brett.rolle("Offline");
        brett.hinweis("");
        getrennt = true;
        brett.neuVerbinden();
    }

    public void aktion() {
        if (!getrennt) {
            revanche();
            return;
        }
        String vorschlag = ziel.getHostString();
        if (ziel.getPort() != ServerVierGewinnt.PORT) vorschlag += ":" + ziel.getPort();
        InetSocketAddress neu = zielLesen(JOptionPane.showInputDialog(null, "Adresse des Gastgebers", vorschlag));
        if (neu == null) return;
        eigenerServer = null;
        ziel = neu;
        brett.rolle("");
        empfangStarten();
    }

    private void stoppen(String text) {
        stand = null;
        gesperrt = true;
        brett.aktionAusblenden();
        brett.status(text);
    }

    public void ziehen(int spalte) {
        if (gesperrt || stand == null || spalte < 1 || spalte > 7) return;
        if (stand.feld(spalte - 1, 0) != '.') {
            brett.status("Diese Spalte ist voll. Wähle eine andere.");
            return;
        }
        gesperrt = true;
        senden(spalte);
    }

    public void revanche() {
        if (stand == null || stand.ergebnis == '-' || revancheGesendet) return;
        revancheGesendet = true;
        brett.aktionAusblenden();
        senden(0);
    }

    private void senden(int spalte) {
        long nummer = stand.nummer;
        new Thread(() -> {
            try {
                if (spalte == 0) revanche(nummer);
                else ziehen(nummer, spalte);
            } catch (IOException e) {
                close();
            }
        }, "Netzversand").start();
    }
}
