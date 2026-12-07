package my_project.model;

import KAGO_framework.control.ViewController;
import KAGO_framework.model.InteractiveGraphicalObject;
import KAGO_framework.view.DrawTool;

import java.awt.event.MouseEvent;

public class VierGewinnt extends InteractiveGraphicalObject {
    private boolean player1Turn = true;
    private boolean player2Turn = false;
    private double x;
    private double y;
    private double width = 60;
    private double height = 60;
    private Spieler spieler;
    public Stein stein;

    public VierGewinnt(double x, double y, Spieler spieler, ViewController viewController){
        this.x = x;
        this.y = y;
        this.spieler = spieler;
        System.out.println("VierGewinnt created");
        viewController.draw(stein);
    }

    @Override
    public void draw(DrawTool drawTool) {
        drawTool.setCurrentColor(125,125,125,150);
        drawTool.drawFilledRectangle(x/4, y/4, 7*width, 6*height);
        drawTool.setCurrentColor(20,20,150,255);
        for (int i = 0; i < 7; i++){
            for (int j = 0; j < 6; j++){
                drawTool.drawRectangle(x/4+i*width, y/4+j*height, width, height);
            }
        }
    }

    public void spiele(){
        if(player1Turn){
            player1Turn = false;
            player2Turn = true;
        }else if(player2Turn){
            player2Turn = false;
            player1Turn = true;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e){
        if (e.getButton() == MouseEvent.BUTTON1) {
            erstelleStein(e.getX());
        }
    }

    public void erstelleStein(int x){
        for (int i = 0; i < 7; i++){
            if (x > this.x/4 && spieler.getmx() < this.x/4 + 8*width){
                if (x > this.x/4+i*this.width){
                    stein = new Stein(this.x/4+i*this.width, this.y/4-height, player1Turn);
                }
            }
        }
    }

}
