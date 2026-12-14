// Fehlende Brettklasse nach eurer VierGewinnt.java aus Commit 945d267 wiederhergestellt.
package my_project.model;

import KAGO_framework.model.InteractiveGraphicalObject;
import KAGO_framework.view.DrawTool;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class Viergewinnt extends InteractiveGraphicalObject {

    private BufferedImage spielbrett;

    public Viergewinnt(double x, double y){
        this.x = x;
        this.y = y;
        width = 60;
        height = 76;
    }

    // Nur die Spielfenster laden das Bild. Der Server braucht nur die Regeln.
    @Override
    public void draw(DrawTool drawTool) {
        if (spielbrett == null){
            try {
                spielbrett = ImageIO.read(Viergewinnt.class.getResource("/graphic/Spielbrett.png"));
            } catch (IOException e){
                throw new IllegalStateException("Spielbrett konnte nicht geladen werden.", e);
            }
        }
        // Die erste Lochmitte liegt bei 50 Pixeln, die halbe Feldhöhe ist 38.
        drawTool.drawImage(spielbrett, x, y - 12);
    }
}
