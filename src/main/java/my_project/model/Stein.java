package my_project.model;

import KAGO_framework.model.GraphicalObject;
import KAGO_framework.view.DrawTool;

import java.awt.*;

public class Stein extends GraphicalObject{
    private double x;
    private double y;
    private double radius = 20;
    private boolean player1Turn;
    private Viergewinnt vierGewinnt;
    private Spieler1 spieler;
    private int spalte;
    private int zeile;

    public Stein(double x, double y, boolean turn, Viergewinnt vierGewinnt, Spieler1 spieler) {
        this.x = x;
        this.y = y;
        this.player1Turn = turn;
        System.out.println("Stein: " + x + " " + y);
        this.vierGewinnt = vierGewinnt;
        this.spieler = spieler;
        // Jeder Stein behält seine eigene Fallhöhe.
        zeile = spieler.getZeile();
        spalte = spieler.getSpalte();
    }

    @Override
    public void draw(DrawTool drawTool){
        if (player1Turn){
            drawTool.setCurrentColor(Color.BLUE);
        }else {
            drawTool.setCurrentColor(Color.RED);
        }
        drawTool.drawCircle(x, y, radius);
        drawTool.drawFilledCircle(x, y, radius);
    }

    @Override
    public void update(double dt){
        animation(dt);
    }

    public void animation(double dt){
        double ziel = this.vierGewinnt.getY() + (6.5 - zeile)*vierGewinnt.getHeight();
        if (this.y < ziel) {
            this.y += 400 * dt;
            if (this.y > ziel){
                this.y = ziel;
            }
        }
    }
}
