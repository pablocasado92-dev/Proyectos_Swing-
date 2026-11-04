package videojuego;

import java.awt.*;
import java.util.Random;

// ENEMIGO: HEREDA DE PERSONAJE (CUADRADO AZUL CLARO DE 50x50)
public class Enemigo extends Personaje {

    private static final Random ALEATORIO = new Random();
    private int dx;
    private int dy;

    public Enemigo(int x, int y) {
        super(Color.CYAN, x, y, 50, 50);

        // Velocidad entre 2 y 4 píxeles y dirección aleatoria (+ o -) para cada eje
        int velX = ALEATORIO.nextInt(3) + 2;
        int velY = ALEATORIO.nextInt(3) + 2;
        dx = ALEATORIO.nextBoolean() ? velX : -velX;
        dy = ALEATORIO.nextBoolean() ? velY : -velY;
    }

    public void moverAutomaticamente(int ancho, int alto) {
        mover(dx, dy);

        if (getX() <= 0 || getX() + getWidth() >= ancho) {
            dx = -dx;
        }

        if (getY() <= 0 || getY() + getHeight() >= alto) {
            dy = -dy;
        }
    }
}

