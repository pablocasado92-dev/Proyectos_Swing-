package videojuego;

import javax.swing.*;

import java.awt.*;

import java.awt.event.*;

import java.util.Random;

// COMPONENTE BASE

class Personaje extends JLabel {

    protected int velocidad = 5;

    public Personaje(String ruta, String alternativa,

            int x, int y, int ancho, int alto) {

        super();

        ImageIcon icono = new ImageIcon(ruta);

        if (icono.getIconWidth() > 0) {

            Image imagen = icono.getImage()

                    .getScaledInstance(

                            ancho, alto, Image.SCALE_SMOOTH);

            setIcon(new ImageIcon(imagen));

        } else {

            setText(alternativa);

            setFont(new Font("Arial", Font.PLAIN, 35));

            setHorizontalAlignment(SwingConstants.CENTER);

        }

        setBounds(x, y, ancho, alto);

    }

    public void mover(int dx, int dy) {

        setLocation(getX() + dx, getY() + dy);

    }

    public boolean colisionaCon(Personaje otro) {

        return getBounds().intersects(otro.getBounds());

    }

}

// JUGADOR: HEREDA DE PERSONAJE

class Jugador extends Personaje {

    public Jugador(int x, int y) {

        super("imagenes/jugador.png", "🚀",

                x, y, 50, 50);

    }

    public void moverIzquierda() {

        if (getX() > 0) {

            mover(-velocidad * 4, 0);

        }

    }

    public void moverDerecha(int anchoPanel) {

        if (getX() + getWidth() < anchoPanel) {

            mover(velocidad * 4, 0);

        }

    }

    public void moverArriba() {

        if (getY() > 0) {

            mover(0, -velocidad * 4);

        }

    }

    public void moverAbajo(int altoPanel) {

        if (getY() + getHeight() < altoPanel) {

            mover(0, velocidad * 4);

        }

    }

}

// ENEMIGO: TAMBIÉN HEREDA DE PERSONAJE

class Enemigo extends Personaje {

    private int dx;

    private int dy;

    public Enemigo(int x, int y) {

        super("imagenes/enemigo.png", "👾",

                x, y, 50, 50);

        dx = 3;

        dy = 2;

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

    public void reaparecer(int ancho, int alto) {

        Random aleatorio = new Random();

        int x = aleatorio.nextInt(

                Math.max(1, ancho - getWidth()));

        int y = aleatorio.nextInt(

                Math.max(1, alto - getHeight()));

        setLocation(x, y);

    }

}

// JUEGO PRINCIPAL

public class JuegoInvasores extends JFrame {

    private JPanel escenario;

    private Jugador jugador;

    private Enemigo enemigo1;

    private Enemigo enemigo2;

    private JLabel etiquetaVidas;

    private int vidas = 3;

    private int puntos = 0;

    private final int ANCHO = 600;

    private final int ALTO = 400;

    private Timer temporizador;

    public JuegoInvasores() {

        setTitle("Invasores");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // ESCENARIO

        escenario = new JPanel(null);

        escenario.setPreferredSize(

                new Dimension(ANCHO, ALTO));

        escenario.setBackground(Color.BLACK);

        jugador = new Jugador(275, 320);

        enemigo1 = new Enemigo(100, 80);

        enemigo2 = new Enemigo(430, 150);

        escenario.add(jugador);

        escenario.add(enemigo1);

        escenario.add(enemigo2);

        add(escenario, BorderLayout.CENTER);

        // INFORMACIÓN

        etiquetaVidas = new JLabel(

                "Vidas: 3    Puntos: 0");

        etiquetaVidas.setForeground(Color.WHITE);

        etiquetaVidas.setBackground(Color.DARK_GRAY);

        etiquetaVidas.setOpaque(true);

        etiquetaVidas.setFont(

                new Font("Arial", Font.BOLD, 18));

        etiquetaVidas.setHorizontalAlignment(

                SwingConstants.CENTER);

        add(etiquetaVidas, BorderLayout.NORTH);

        // BOTONES DE MOVIMIENTO

        JPanel controles = new JPanel(

                new FlowLayout());

        JButton izquierda = new JButton("←");

        JButton derecha = new JButton("→");

        JButton arriba = new JButton("↑");

        JButton abajo = new JButton("↓");

        izquierda.addActionListener(e ->

        jugador.moverIzquierda());

        derecha.addActionListener(e ->

        jugador.moverDerecha(escenario.getWidth()));

        arriba.addActionListener(e ->

        jugador.moverArriba());

        abajo.addActionListener(e ->

        jugador.moverAbajo(escenario.getHeight()));

        controles.add(izquierda);

        controles.add(derecha);

        controles.add(arriba);

        controles.add(abajo);

        add(controles, BorderLayout.SOUTH);

        pack();

        setLocationRelativeTo(null);

        setResizable(false);

        // MOVIMIENTO AUTOMÁTICO Y COLISIONES

        temporizador = new Timer(20, e -> actualizarJuego());

        temporizador.start();

        setVisible(true);

    }

    private void actualizarJuego() {

        enemigo1.moverAutomaticamente(

                escenario.getWidth(),

                escenario.getHeight());

        enemigo2.moverAutomaticamente(

                escenario.getWidth(),

                escenario.getHeight());

        comprobarColisiones();

    }

    private void comprobarColisiones() {

        if (jugador.colisionaCon(enemigo1)) {

            procesarColision(enemigo1);

        }

        if (jugador.colisionaCon(enemigo2)) {

            procesarColision(enemigo2);

        }

    }

    private void procesarColision(Enemigo enemigo) {

        vidas--;

        enemigo.reaparecer(

                escenario.getWidth(),

                escenario.getHeight());

        etiquetaVidas.setText(

                "Vidas: " + vidas +

                        "    Puntos: " + puntos);

        if (vidas <= 0) {

            temporizador.stop();

            JOptionPane.showMessageDialog(

                    this,

                    "Fin del juego. Puntos: " + puntos);

            System.exit(0);

        }

    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(

                () -> new JuegoInvasores());

    }

}
