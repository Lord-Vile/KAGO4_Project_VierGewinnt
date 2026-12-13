package my_project.model;

import KAGO_framework.model.abitur.netz.Server;

public class ServerVierGewinnt extends Server {
    private Teilnehmer spieler1;
    private Teilnehmer spieler2;

    public ServerVierGewinnt(int pPort) {
        super(pPort);
    }

    @Override
    public void processNewConnection(String pClientIP, int pClientPort) {
        if(spieler1 == null){
            spieler1 = new Teilnehmer(pClientIP, pClientPort, "ROT");
            send(pClientIP, pClientPort, "FARBE:ROT");
        }else if(spieler2 == null){
            spieler2 = new Teilnehmer(pClientIP, pClientPort, "BLAU");
            send(pClientIP, pClientPort, "FARBE:BLAU");
        }
    }

    @Override
    public void processMessage(String pClientIP, int pClientPort, String pMessage) {
        // Person 2
    }

    @Override
    public void processClosingConnection(String pClientIP, int pClientPort) {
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

    }
}