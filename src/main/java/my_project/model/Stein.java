package my_project.model;

import KAGO_framework.model.GraphicalObject;
import KAGO_framework.view.DrawTool;

import java.awt.*;

public class Stein extends GraphicalObject{
    private double x;
    private double y;
    private double radius = 15;
    private boolean player1Turn;
    private VierGewinnt vierGewinnt;
    private int spalte;
    private int zeile[];
    private boolean animationFinished = true;

    public Stein(double x, double y, boolean turn, VierGewinnt vierGewinnt) {
        this.x = x;
        this.y = y;
        this.player1Turn = turn;
        System.out.println("Stein: " + x + " " + y);
        this.vierGewinnt = vierGewinnt;
        zeile = new int[5];
        zeile = vierGewinnt.getZeile();
        spalte = vierGewinnt.getSpalte();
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
        if (this.y <= this.vierGewinnt.getY() + (6.5 - zeile[spalte])*vierGewinnt.getHeight()) {
            this.y += 200 * dt;
        }
    }
}
