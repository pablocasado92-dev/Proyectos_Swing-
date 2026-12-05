package videojuego;

import java.awt.*;

/**
 * Representa al personaje controlado por el jugador dentro del escenario.
 *
 * <p>Se muestra como un cuadrado rojo ({@link java.awt.Color#RED}) de 25x25 píxeles,
 * la mitad de tamaño que un {@link Enemigo}, y restringe cada movimiento a los
 * límites visibles del panel de juego.</p>
 *
 * @author Pablo Casado
 * @version 1.0
 * @see Personaje
 * @see RunAndHide
 */
public class Jugador extends Personaje {

    /**
     * Crea al jugador en la posición inicial indicada con tamaño fijo de 25x25 píxeles y color rojo.
     *
     * @param x coordenada horizontal inicial en píxeles
     * @param y coordenada vertical inicial en píxeles
     */
    public Jugador(int x, int y) {
        super(Color.RED, x, y, 25, 25);
    }

    /**
     * Desplaza al jugador hacia la izquierda una distancia fija ({@code velocidad * 4}, 20 píxeles),
     * impidiendo que sobrepase el borde izquierdo del escenario ({@code x = 0}).
     */
    public void moverIzquierda() {
        int nuevoX = Math.max(0, getX() - velocidad * 4);
        setLocation(nuevoX, getY());
    }

    /**
     * Desplaza al jugador hacia la derecha una distancia fija ({@code velocidad * 4}, 20 píxeles),
     * impidiendo que sobrepase el borde derecho del panel contenedor.
     *
     * @param anchoPanel anchura actual del escenario en píxeles
     */
    public void moverDerecha(int anchoPanel) {
        int maxX = Math.max(0, anchoPanel - getWidth());
        int nuevoX = Math.min(maxX, getX() + velocidad * 4);
        setLocation(nuevoX, getY());
    }

    /**
     * Desplaza al jugador hacia arriba una distancia fija ({@code velocidad * 4}, 20 píxeles),
     * impidiendo que sobrepase el borde superior del escenario ({@code y = 0}).
     */
    public void moverArriba() {
        int nuevoY = Math.max(0, getY() - velocidad * 4);
        setLocation(getX(), nuevoY);
    }

    /**
     * Desplaza al jugador hacia abajo una distancia fija ({@code velocidad * 4}, 20 píxeles),
     * impidiendo que sobrepase el borde inferior del panel contenedor.
     *
     * @param altoPanel altura actual del escenario en píxeles
     */
    public void moverAbajo(int altoPanel) {
        int maxY = Math.max(0, altoPanel - getHeight());
        int nuevoY = Math.min(maxY, getY() + velocidad * 4);
        setLocation(getX(), nuevoY);
    }
}

