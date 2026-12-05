package videojuego;

import java.awt.*;
import java.util.Random;

/**
 * Representa un enemigo autónomo del videojuego que se desplaza de forma continua y rebota
 * contra los bordes del escenario.
 *
 * <p>Se muestra como un cuadrado de color cian ({@link java.awt.Color#CYAN}) de 50x50 píxeles.
 * Al instanciarse elige de manera aleatoria su velocidad por eje (entre 2 y 4 píxeles por
 * fotograma) y su sentido inicial de movimiento.</p>
 *
 * @author Pablo Casado
 * @version 1.0
 * @see Personaje
 * @see RunAndHide
 */
public class Enemigo extends Personaje {

    /**
     * Generador de números aleatorios compartido para inicializar la velocidad y el sentido de cada enemigo.
     */
    private static final Random ALEATORIO = new Random();

    /**
     * Desplazamiento horizontal en píxeles aplicado en cada fotograma (positivo derecha, negativo izquierda).
     */
    private int dx;

    /**
     * Desplazamiento vertical en píxeles aplicado en cada fotograma (positivo abajo, negativo arriba).
     */
    private int dy;

    /**
     * Crea un nuevo enemigo de 50x50 píxeles en la posición indicada con velocidad y dirección aleatorias.
     *
     * @param x coordenada horizontal inicial en píxeles
     * @param y coordenada vertical inicial en píxeles
     */
    public Enemigo(int x, int y) {
        super(Color.CYAN, x, y, 50, 50);

        // Velocidad entre 2 y 4 píxeles y dirección aleatoria (+ o -) para cada eje
        int velX = ALEATORIO.nextInt(3) + 2;
        int velY = ALEATORIO.nextInt(3) + 2;
        dx = ALEATORIO.nextBoolean() ? velX : -velX;
        dy = ALEATORIO.nextBoolean() ? velY : -velY;
    }

    /**
     * Avanza un paso según su vector de velocidad {@code (dx, dy)} e invierte el sentido en el eje
     * correspondiente cuando alcanza o supera alguno de los bordes del escenario.
     *
     * @param ancho anchura del escenario en píxeles para controlar el rebote horizontal
     * @param alto  altura del escenario en píxeles para controlar el rebote vertical
     */
    public void moverAutomaticamente(int ancho, int alto) {
        mover(dx, dy);

        // Rebote contra las paredes izquierda y derecha
        if (getX() <= 0 || getX() + getWidth() >= ancho) {
            dx = -dx;
        }

        // Rebote contra los bordes superior e inferior
        if (getY() <= 0 || getY() + getHeight() >= alto) {
            dy = -dy;
        }
    }
}

