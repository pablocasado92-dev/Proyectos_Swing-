package videojuego;

import javax.swing.*;
import java.awt.*;

/**
 * Clase base gráfica que representa cualquier personaje o entidad rectangular del videojuego.
 *
 * <p>Extiende {@link javax.swing.JLabel} configurándose como un componente opaco con color de fondo,
 * posición y tamaño propios, proporcionando además desplazamiento relativo y detección de colisiones
 * mediante sus límites rectangulares.</p>
 *
 * @author Pablo Casado
 * @version 1.0
 * @see Jugador
 * @see Enemigo
 */
public class Personaje extends JLabel {

    /**
     * Velocidad base de desplazamiento en píxeles empleada como referencia por las subclases.
     */
    protected int velocidad = 5;

    /**
     * Crea un nuevo personaje rectangular visible en la posición y dimensiones indicadas.
     *
     * @param color color de relleno del rectángulo que representa al personaje
     * @param x     coordenada horizontal inicial en píxeles respecto al contenedor
     * @param y     coordenada vertical inicial en píxeles respecto al contenedor
     * @param ancho anchura del personaje en píxeles
     * @param alto  altura del personaje en píxeles
     */
    public Personaje(Color color, int x, int y, int ancho, int alto) {
        super();
        // Obligatorio en JLabel para que se pinte el color de fondo
        setOpaque(true);
        setBackground(color);
        setBounds(x, y, ancho, alto);
    }

    /**
     * Desplaza el personaje de forma relativa sumando incrementos a su posición actual.
     *
     * @param dx desplazamiento horizontal en píxeles (positivo hacia la derecha, negativo hacia la izquierda)
     * @param dy desplazamiento vertical en píxeles (positivo hacia abajo, negativo hacia arriba)
     */
    public void mover(int dx, int dy) {
        setLocation(getX() + dx, getY() + dy);
    }

    /**
     * Comprueba si este personaje colisiona con otro comprobando la intersección de sus áreas.
     *
     * @param otro el otro personaje con el que se desea comprobar la colisión
     * @return {@code true} si los rectángulos delimitadores de ambos personajes se solapan;
     *         {@code false} en caso contrario
     */
    public boolean colisionaCon(Personaje otro) {
        return getBounds().intersects(otro.getBounds());
    }
}

