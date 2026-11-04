package videojuego;

import javax.swing.*;
import java.awt.*;

// COMPONENTE BASE
public class Personaje extends JLabel {

    protected int velocidad = 5;

    public Personaje(Color color, int x, int y, int ancho, int alto) {
        super();
        setOpaque(true);
        setBackground(color);
        setBounds(x, y, ancho, alto);
    }

    public void mover(int dx, int dy) {
        setLocation(getX() + dx, getY() + dy);
    }

    public boolean colisionaCon(Personaje otro) {
        return getBounds().intersects(otro.getBounds());
    }
}

