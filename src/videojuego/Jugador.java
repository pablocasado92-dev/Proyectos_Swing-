package videojuego;

import java.awt.*;

// JUGADOR: HEREDA DE PERSONAJE (CUADRADO ROJO, MITAD DE TAMAÑO QUE EL ENEMIGO: 25x25)
public class Jugador extends Personaje {

    public Jugador(int x, int y) {
        super(Color.RED, x, y, 25, 25);
    }

    public void moverIzquierda() {
        int nuevoX = Math.max(0, getX() - velocidad * 4);
        setLocation(nuevoX, getY());
    }

    public void moverDerecha(int anchoPanel) {
        int maxX = Math.max(0, anchoPanel - getWidth());
        int nuevoX = Math.min(maxX, getX() + velocidad * 4);
        setLocation(nuevoX, getY());
    }

    public void moverArriba() {
        int nuevoY = Math.max(0, getY() - velocidad * 4);
        setLocation(getX(), nuevoY);
    }

    public void moverAbajo(int altoPanel) {
        int maxY = Math.max(0, altoPanel - getHeight());
        int nuevoY = Math.min(maxY, getY() + velocidad * 4);
        setLocation(getX(), nuevoY);
    }
}

