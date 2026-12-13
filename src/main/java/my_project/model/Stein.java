package my_project.model;

import KAGO_framework.model.GraphicalObject;
import KAGO_framework.view.DrawTool;
import java.awt.Color;
import java.awt.Font;

/** Die Zielposition steht beim Einwurf fest, auch wenn schon der nächste Zug folgt. */
public class Stein extends GraphicalObject {
    private final double zielY;
    private final char farbe;

    public Stein(double x, double zielY, char farbe) {
        this.x = x;
        this.y = 68;
        this.zielY = zielY;
        this.farbe = farbe;
        radius = 23;
    }

    @Override public void update(double dt) {
        y = Math.min(zielY, y + 740 * dt);
    }

    @Override public void draw(DrawTool d) {
        d.setCurrentColor(farbe == 'B' ? new Color(32, 99, 215) : new Color(206, 56, 49));
        d.drawFilledCircle(x, y, radius);
        d.setCurrentColor(Color.WHITE);
        d.formatText("SansSerif", Font.BOLD, 16);
        d.drawText(x - 6, y + 6, Character.toString(farbe));
    }
}
