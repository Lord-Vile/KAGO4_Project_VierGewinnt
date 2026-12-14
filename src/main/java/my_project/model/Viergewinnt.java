// *** KI generiert ***
// Fehlende Brettklasse nach eurer VierGewinnt.java aus Commit 945d267 wiederhergestellt.
package my_project.model;

import KAGO_framework.model.InteractiveGraphicalObject;
import KAGO_framework.view.DrawTool;

public class Viergewinnt extends InteractiveGraphicalObject {

    public Viergewinnt(double x, double y){
        this.x = x;
        this.y = y;
        width = 60;
        height = 60;
    }
    // *** Ende KI-Generierung ***

    // Originale Zeichenmethode aus VierGewinnt.java (945d267).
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
}
