package my_project.model;

import KAGO_framework.model.InteractiveGraphicalObject;

import java.awt.event.MouseEvent;

public class Spieler extends InteractiveGraphicalObject {

    private int mx;

    public Spieler() {

    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            setmx(e.getX());
            System.out.println(getmx());
        }
    }

    public int getmx() {
        return this.mx;
    }

    public void setmx(int mx) {
        this.mx = mx;
    }
}
