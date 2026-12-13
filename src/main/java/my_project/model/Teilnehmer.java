package my_project.model;

public class Teilnehmer {
    private String ip;
    private int port;
    private String farbe;

    public Teilnehmer(String ip, int port, String farbe) {
        this.ip = ip;
        this.port = port;
        this.farbe = farbe;
    }

    public String getIp() { return ip; }
    public int getPort() { return port; }
    public String getFarbe() { return farbe; }
}

