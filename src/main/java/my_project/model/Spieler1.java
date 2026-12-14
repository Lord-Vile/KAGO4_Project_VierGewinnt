package my_project.model;

import KAGO_framework.model.InteractiveGraphicalObject;
// *** KI generiert ***
import KAGO_framework.model.abitur.datenstrukturen.List;
// *** Ende KI-Generierung ***
import KAGO_framework.view.DrawTool;

import java.awt.event.MouseEvent;

public class Spieler1 extends InteractiveGraphicalObject {
    private boolean player1Turn = true;
    private boolean player2Turn = false;
    private boolean played = false;
    private double x;
    private double y;
    private double width = 60;
    private double height = 60;
    private int spalte;
    // *** KI generiert ***
    // Jede der sieben Spalten enthält die Spielernummern von unten nach oben.
    private List<List<Integer>> zeile = new List<List<Integer>>();
    private int zuege = 0;
    private String ergebnis = "";
    private ClientVierGewinnt client;
    // *** Ende KI-Generierung ***
    private boolean zähleZeile;
    private double timer = 0;

    public Spieler1(Viergewinnt vierGewinnt) {
        this.x = vierGewinnt.getX();
        this.y = vierGewinnt.getY();
        System.out.println("VierGewinnt created");
        // *** KI generiert ***
        for (int i = 0; i < 7; i++){
            zeile.append(new List<Integer>());
        }
        // *** Ende KI-Generierung ***
    }

    @Override
    public void update(double dt){
        // *** KI generiert ***
        // Erst den letzten Stein vom ProgramController zeichnen lassen.
        if (client != null && !played && !zähleZeile){
            client.aktualisieren(this);
        }
        // *** Ende KI-Generierung ***
        if (timer > 0){
            timer -= dt;
        }

        if (zähleZeile){
            // *** KI generiert ***
            int nummer = 1;
            if (player2Turn){
                nummer = 2;
            }
            getSpalte(spalte).append(nummer);
            zuege++;
            int reihe = getZeile() - 1;
            if (vier(1,0,reihe,nummer) || vier(0,1,reihe,nummer)
                    || vier(1,1,reihe,nummer) || vier(1,-1,reihe,nummer)){
                if (player1Turn){
                    ergebnis = "Blau gewinnt!";
                } else {
                    ergebnis = "Rot gewinnt!";
                }
            } else if (zuege == 42){
                ergebnis = "Unentschieden!";
            }
            // Der Controller darf den Stein erst nach dem Eintragen zeichnen.
            played = true;
            // *** Ende KI-Generierung ***
            zähleZeile = false;
        }
    }
    @Override
    public void mousePressed(MouseEvent e){
        if (e.getButton() == MouseEvent.BUTTON1 && timer <= 0) {
            System.out.println("VierGewinnt clicked");
            erstelleStein(e.getX());
        }
    }

    public void erstelleStein(int x){
        // *** KI generiert ***
        if (played || zähleZeile || !ergebnis.isEmpty()){
            return;
        }
        if (x > this.x && x < this.x + 7*width){
            int nummer = (int) ((x - this.x) / width);
            if (client == null){
                waehleSpalte(nummer);
            } else if (getStein(nummer,5) == 0){
                client.zugSenden(nummer, player1Turn);
            } else {
                System.out.println("Spalte voll!");
            }
        }
    }

    public void setClient(ClientVierGewinnt client){
        this.client = client;
    }

    // Lokal sofort, im Netzwerk erst nach der Bestätigung durch den Server.
    public boolean waehleSpalte(int nummer){
        if (nummer < 0 || nummer >= 7 || played || zähleZeile || !ergebnis.isEmpty()){
            return false;
        }
        spalte = nummer;
        if (getZeile() >= 6){
            System.out.println("Spalte voll!");
            return false;
        }
        zähleZeile = true;
        if (client == null){
            timer = 2;
        }
        return true;
    }

    // Der bisherige Spielerwechsel aus dem ProgramController wird auch auf dem Server gebraucht.
    public void spielerWechseln(){
        if (player1Turn) {
            player1Turn = false;
            player2Turn = true;
        } else {
            player1Turn = true;
            player2Turn = false;
        }
    }
    // *** Ende KI-Generierung ***

    public boolean getPlayed() {
        return played;
    }

    public void setPlayed(boolean played) {
        this.played = played;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return y;
    }

    @Override
    public double getWidth() {
        return width;
    }

    @Override
    public double getHeight() {
        return height;
    }

    public int getSpalte() {
        return spalte;
    }

    public boolean getPlayer1Turn() {
        return player1Turn;
    }

    public void setPlayer1Turn(boolean player1Turn) {
        this.player1Turn = player1Turn;
    }

    public boolean getPlayer2Turn() {
        return player2Turn;
    }

    public void setPlayer2Turn(boolean player2Turn) {
        this.player2Turn = player2Turn;
    }

    // *** KI generiert ***
    private List<Integer> getSpalte(int nummer){
        zeile.toFirst();
        for (int i = 0; i < nummer; i++){
            zeile.next();
        }
        return zeile.getContent();
    }

    public int getZeile() {
        List<Integer> steine = getSpalte(spalte);
        int anzahl = 0;
        steine.toFirst();
        while (steine.hasAccess()){
            anzahl++;
            steine.next();
        }
        return anzahl;
    }

    // 0 bedeutet leer oder außerhalb des Bretts.
    private int getStein(int spalte, int reihe){
        if (spalte < 0 || spalte >= 7 || reihe < 0 || reihe >= 6){
            return 0;
        }
        List<Integer> steine = getSpalte(spalte);
        steine.toFirst();
        for (int i = 0; i < reihe; i++){
            steine.next();
        }
        if (steine.hasAccess()){
            return steine.getContent();
        }
        return 0;
    }

    // Vom letzten Stein aus in beide Richtungen zählen.
    private boolean vier(int dx, int dy, int reihe, int nummer){
        int anzahl = 1;
        int i = 1;
        while (getStein(spalte + i*dx, reihe + i*dy) == nummer){
            anzahl++;
            i++;
        }
        i = 1;
        while (getStein(spalte - i*dx, reihe - i*dy) == nummer){
            anzahl++;
            i++;
        }
        return anzahl >= 4;
    }

    @Override
    public void draw(DrawTool drawTool){
        if (!ergebnis.isEmpty()){
            drawTool.setCurrentColor(20,20,150,255);
            drawTool.drawText(x, y + 6*height + 30, ergebnis);
        } else if (client != null){
            drawTool.setCurrentColor(20,20,150,255);
            drawTool.drawText(x, y + 6*height + 30, client.getMeldung(player1Turn));
        }
    }
    // *** Ende KI-Generierung ***


}
