package my_project.model;

import KAGO_framework.control.ViewController;
import KAGO_framework.model.InteractiveGraphicalObject;
import KAGO_framework.view.DrawTool;

import java.awt.event.MouseEvent;

public class VierGewinnt extends InteractiveGraphicalObject {
    private boolean player1Turn = true;
    private boolean player2Turn = false;
    private boolean played = false;
    private double x;
    private double y;
    private double width = 60;
    private double height = 60;
    private int spalte;
    private int zeile[];
    private boolean zähleZeile;
    private double timer = 0;

    public VierGewinnt(double x, double y){
        this.x = x;
        this.y = y;
        System.out.println("VierGewinnt created");
        zeile = new int[6];
    }

    @Override
    public void draw(DrawTool drawTool) {
        drawTool.setCurrentColor(125,125,125,150);
        drawTool.drawFilledRectangle(x, y, 7*width, 6*height);
        drawTool.setCurrentColor(20,20,150,255);
        for (int i = 0; i < 7; i++){
            for (int j = 0; j < 6; j++){
                drawTool.drawRectangle(x+i*width, y+j*height, width, height);
            }
        }
    }

    @Override
    public void update(double dt){
        if (timer > 0){
            timer -= dt;
        }

        if (zähleZeile){
            zeile[spalte]++;
            zähleZeile = false;
        }
    }
    @Override
    public void mousePressed(MouseEvent e){
        if (e.getButton() == MouseEvent.BUTTON1 && timer <= 0) {
            System.out.println("VierGewinnt clicked");
            erstelleStein(e.getX());
            timer = 2;
        }
    }

    public void erstelleStein(int x){
        if (x > this.x && x < this.x + 7*width){
            spalte = (int) ((x - this.x) / width);
            if (zeile[spalte] <= 5){
                zähleZeile = true;
                played = true;
            } else {
                System.out.println("Spalte voll!");
            }
        }
    }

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

    public int[] getZeile() {
        return zeile;
    }


}
