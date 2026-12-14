package my_project.model;

import KAGO_framework.model.abitur.netz.Server;

public class ServerVierGewinnt extends Server {
    private Teilnehmer spieler1;
    private Teilnehmer spieler2;
    private Spieler1 spieler;
    private boolean beendet;

    public ServerVierGewinnt(int pPort) {
        super(pPort);
    }

    @Override
    public synchronized void processNewConnection(String pClientIP, int pClientPort) {
        if (beendet || spieler2 != null) {
            send(pClientIP, pClientPort, "BELEGT");
            closeConnection(pClientIP, pClientPort);
            return;
        }
        if(spieler1 == null){
            spieler1 = new Teilnehmer(pClientIP, pClientPort, "ROT");
            send(pClientIP, pClientPort, "FARBE:ROT");
        }else if(spieler2 == null){
            spieler2 = new Teilnehmer(pClientIP, pClientPort, "BLAU");
            send(pClientIP, pClientPort, "FARBE:BLAU");
            spieler = new Spieler1(new Viergewinnt(0,0));
            sendToAll("START");
        }
    }

    @Override
    public synchronized void processMessage(String pClientIP, int pClientPort, String pMessage) {
        // Person 2
        if ("NEUSTART".equals(pMessage) && spieler != null && spieler.istVorbei()){
            if ((spieler1.getIp().equals(pClientIP) && spieler1.getPort() == pClientPort)
                    || (spieler2.getIp().equals(pClientIP) && spieler2.getPort() == pClientPort)){
                spieler.neueRunde();
                sendToAll("NEUSTART");
                return;
            }
        }
        if (spieler == null || !pMessage.startsWith("ZUG ") || pMessage.length() != 5) {
            send(pClientIP, pClientPort, "FEHLER");
            return;
        }

        // Im Spiel beginnt Blau. Beim Verbinden bekommt der zweite Teilnehmer Blau.
        Teilnehmer amZug = spieler1;
        if (spieler.getPlayer1Turn()) {
            amZug = spieler2;
        }
        int spalte = pMessage.charAt(4) - '1';
        if (!amZug.getIp().equals(pClientIP) || amZug.getPort() != pClientPort
                || !spieler.waehleSpalte(spalte)) {
            send(pClientIP, pClientPort, "FEHLER");
            return;
        }

        // Der Server verwendet dieselben Spielregeln wie die beiden Fenster.
        spieler.update(0);
        spieler.setPlayed(false);
        spieler.spielerWechseln();
        sendToAll(pMessage);
    }

    @Override
    public synchronized void processClosingConnection(String pClientIP, int pClientPort) {
        if (spieler1 != null && spieler1.getIp().equals(pClientIP) && spieler1.getPort() == pClientPort) {
            spieler1 = null;
            if (spieler2 != null) {
                send(spieler2.getIp(), spieler2.getPort(), "GEGNER_WEG");
                //Spielfeld muss noch gecleared werden
            }
        }else if(spieler2 != null && spieler2.getIp().equals(pClientIP) && spieler2.getPort() == pClientPort) {
            spieler2 = null;
            if (spieler1 != null) {
                send(spieler1.getIp(), spieler1.getPort(), "GEGNER_WEG");
                //Spielfeld muss noch gecleared werden
            }
        }
        if (spieler1 == null || spieler2 == null) {
            spieler = null;
            beendet = true;
        }
    }
}
