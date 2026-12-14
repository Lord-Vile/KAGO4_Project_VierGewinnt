package my_project.model;

import KAGO_framework.model.abitur.datenstrukturen.Queue;
import KAGO_framework.model.abitur.netz.Client;
import javax.swing.JOptionPane;

public class ClientVierGewinnt extends Client {
    private static final int PORT = 5555;
    private Queue<String> nachrichten;
    private boolean blau;
    private boolean gestartet;
    private boolean gesendet;
    private boolean beendet;
    private ServerVierGewinnt eigenerServer;
    private String meldung = "Verbinde ...";

    public ClientVierGewinnt(String ip){
        super(ip, PORT);
    }

    public static ClientVierGewinnt auswaehlen(){
        String ip = JOptionPane.showInputDialog(
                "Lokal zu zweit: Feld leer lassen\nSpiel anbieten: host eingeben\nBeitreten: IP des Gastgebers eingeben");
        if (ip == null || ip.trim().isEmpty()){
            return null;
        }
        ip = ip.trim();
        ServerVierGewinnt server = null;
        if (ip.equalsIgnoreCase("host")){
            server = new ServerVierGewinnt(PORT);
            if (!server.isOpen()){
                JOptionPane.showMessageDialog(null, "Port 5555 belegt. Das Spiel startet lokal.");
                return null;
            }
            ip = "127.0.0.1";
        }
        ClientVierGewinnt client = new ClientVierGewinnt(ip);
        if (!client.isConnected()){
            if (server != null){
                server.close();
            }
            JOptionPane.showMessageDialog(null, "Verbindung fehlgeschlagen. Das Spiel startet lokal.");
            return null;
        }
        client.eigenerServer = server;
        return client;
    }

    // KAGO kann schon während des Verbindungsaufbaus die erste Zeile liefern.
    @Override
    public synchronized void processMessage(String nachricht){
        if (nachrichten == null){
            nachrichten = new Queue<String>();
        }
        nachrichten.enqueue(nachricht);
    }

    public synchronized void aktualisieren(Spieler1 spieler){
        if (nachrichten == null || nachrichten.isEmpty()){
            if (!isConnected() && !beendet){
                gestartet = false;
                beendet = true;
                meldung = "Verbindung getrennt. Bitte neu starten.";
            }
            return;
        }
        String nachricht = nachrichten.front();
        nachrichten.dequeue();
        if (nachricht.equals("FARBE:BLAU")){
            blau = true;
            meldung = "Du bist Blau.";
        } else if (nachricht.equals("FARBE:ROT")){
            blau = false;
            meldung = "Du bist Rot. Warte auf Blau ...";
        } else if (nachricht.equals("START")){
            gestartet = true;
        } else if (nachricht.startsWith("ZUG ") && nachricht.length() == 5){
            int spalte = nachricht.charAt(4) - '1';
            spieler.waehleSpalte(spalte);
            gesendet = false;
        } else if (nachricht.equals("NEUSTART")){
            gesendet = false;
            spieler.neustartAnfordern();
        } else if (nachricht.equals("FEHLER")){
            gesendet = false;
        } else if (nachricht.equals("BELEGT")){
            beendet = true;
            meldung = "Spiel belegt.";
            close();
        } else if (nachricht.equals("GEGNER_WEG")){
            gestartet = false;
            beendet = true;
            meldung = "Verbindung getrennt. Bitte neu starten.";
            close();
        }
    }

    public boolean istBeendet(){
        return beendet;
    }

    public ClientVierGewinnt neuVerbinden(){
        close();
        if (eigenerServer != null){
            eigenerServer.close();
        }
        return auswaehlen();
    }

    public void neustartSenden(){
        if (gestartet && !gesendet){
            gesendet = true;
            send("NEUSTART");
        }
    }

    public void zugSenden(int spalte, boolean player1Turn){
        if (gestartet && !gesendet && blau == player1Turn){
            gesendet = true;
            send("ZUG " + (spalte + 1));
        }
    }

    public String getMeldung(boolean player1Turn){
        if (!gestartet){
            return meldung;
        }
        String farbe = "Rot";
        if (blau){
            farbe = "Blau";
        }
        if (gesendet){
            return farbe + " - warte auf Bestätigung ...";
        }
        if (blau == player1Turn){
            return farbe + " - du bist am Zug.";
        }
        return farbe + " - dein Gegner ist am Zug.";
    }
}
