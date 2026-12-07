package my_project.model;

import KAGO_framework.model.GraphicalObject;
import KAGO_framework.view.DrawTool;

import java.awt.*;

public class Stein extends GraphicalObject{
    private double x;
    private double y;
    private double radius = 15;
    private boolean player1Turn;

    public Stein(double x, double y, boolean turn) {
        this.x = x;
        this.y = y;
        this.player1Turn = turn;
        System.out.println("Stein" + x + " " + y);
    }

    public void draw(DrawTool drawTool){
        if (player1Turn){
            drawTool.setCurrentColor(Color.BLUE);
        }else {
            drawTool.setCurrentColor(Color.RED);
        }
        drawTool.drawCircle(x, y, radius);
    }
}
