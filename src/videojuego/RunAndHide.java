package videojuego;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

// JUEGO PRINCIPAL
public class RunAndHide extends JFrame {

    private JPanel panelInicio;
    private JPanel escenario;
    private JPanel panelGameOver;
    private Jugador jugador;
    private ArrayList<Enemigo> enemigos = new ArrayList<>();
    private JLabel etiquetaTiempo;

    private JButton btnIzquierda;
    private JButton btnDerecha;
    private JButton btnArriba;
    private JButton btnAbajo;

    private int segundos = 0;
    private int contadorTicks = 0;

    private final int ANCHO = 600;
    private final int ALTO = 400;

    private Random aleatorio = new Random();
    private Timer temporizador;

    public RunAndHide() {
        setTitle("Run and Hide");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ESCENARIO DE JUEGO
        escenario = new JPanel(null);
        escenario.setPreferredSize(new Dimension(ANCHO, ALTO));
        escenario.setBackground(Color.BLACK);

        jugador = new Jugador(287, 320);
        escenario.add(jugador);

        // PANTALLAS DE INICIO Y GAME OVER
        crearPanelInicio();
        crearPanelGameOver();

        // Empezamos mostrando la pantalla de inicio
        add(panelInicio, BorderLayout.CENTER);

        // INFORMACIÓN SUPERIOR (TIEMPO)
        etiquetaTiempo = new JLabel("Tiempo: 0 s");
        etiquetaTiempo.setForeground(Color.WHITE);
        etiquetaTiempo.setBackground(Color.DARK_GRAY);
        etiquetaTiempo.setOpaque(true);
        etiquetaTiempo.setFont(new Font("Arial", Font.BOLD, 18));
        etiquetaTiempo.setHorizontalAlignment(SwingConstants.CENTER);
        add(etiquetaTiempo, BorderLayout.NORTH);

        // BOTONES DE MOVIMIENTO (DISPUESTOS COMO LAS FLECHAS DEL TECLADO)
        JPanel controles = new JPanel(new FlowLayout());
        JPanel panelFlechas = new JPanel(new GridLayout(2, 3, 5, 5));

        btnIzquierda = new JButton("←");
        btnDerecha = new JButton("→");
        btnArriba = new JButton("↑");
        btnAbajo = new JButton("↓");

        btnIzquierda.addActionListener(e -> jugador.moverIzquierda());
        btnDerecha.addActionListener(e -> jugador.moverDerecha(escenario.getWidth()));
        btnArriba.addActionListener(e -> jugador.moverArriba());
        btnAbajo.addActionListener(e -> jugador.moverAbajo(escenario.getHeight()));

        // Fila 1: [vacío] [↑] [vacío]
        panelFlechas.add(new JLabel(""));
        panelFlechas.add(btnArriba);
        panelFlechas.add(new JLabel(""));

        // Fila 2: [←] [↓] [→]
        panelFlechas.add(btnIzquierda);
        panelFlechas.add(btnAbajo);
        panelFlechas.add(btnDerecha);

        controles.add(panelFlechas);
        add(controles, BorderLayout.SOUTH);

        // En la pantalla de inicio los botones de movimiento están desactivados
        activarBotonesMovimiento(false);

        pack();
        setLocationRelativeTo(null);

        // En la pantalla de inicio SÍ se permite redimensionar la ventana
        setResizable(true);

        // Temporizador preparado (se arranca al pulsar "Empezar a jugar")
        temporizador = new Timer(20, e -> actualizarJuego());

        setVisible(true);
    }

    private void crearPanelInicio() {
        panelInicio = new JPanel();
        panelInicio.setPreferredSize(new Dimension(ANCHO, ALTO));
        panelInicio.setBackground(Color.BLACK);
        panelInicio.setLayout(new GridBagLayout());

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("RUN AND HIDE");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 36));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnEmpezar = new JButton("Empezar a jugar");
        btnEmpezar.setFont(new Font("Arial", Font.BOLD, 16));
        btnEmpezar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnEmpezar.addActionListener(e -> iniciarPartida());

        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(20));
        contenido.add(btnEmpezar);

        panelInicio.add(contenido);
    }

    private void crearPanelGameOver() {
        panelGameOver = new JPanel();
        panelGameOver.setPreferredSize(new Dimension(ANCHO, ALTO));
        panelGameOver.setBackground(Color.BLACK);
        panelGameOver.setLayout(new GridBagLayout());

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel textoGameOver = new JLabel("GAME OVER");
        textoGameOver.setForeground(Color.RED);
        textoGameOver.setFont(new Font("Arial", Font.BOLD, 40));
        textoGameOver.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.setFont(new Font("Arial", Font.BOLD, 16));
        btnReiniciar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnReiniciar.addActionListener(e -> iniciarPartida());

        JButton btnInicio = new JButton("Volver al inicio");
        btnInicio.setFont(new Font("Arial", Font.PLAIN, 14));
        btnInicio.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnInicio.addActionListener(e -> mostrarInicio());

        contenido.add(textoGameOver);
        contenido.add(Box.createVerticalStrut(20));
        contenido.add(btnReiniciar);
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(btnInicio);

        panelGameOver.add(contenido);
    }

    private void iniciarPartida() {
        // Durante el juego NO se permite redimensionar la ventana
        setResizable(false);

        segundos = 0;
        contadorTicks = 0;
        etiquetaTiempo.setText("Tiempo: 0 s");

        remove(panelInicio);
        remove(panelGameOver);
        add(escenario, BorderLayout.CENTER);
        revalidate();

        int anchoActual = escenario.getWidth() > 0 ? escenario.getWidth() : ANCHO;
        int altoActual = escenario.getHeight() > 0 ? escenario.getHeight() : ALTO;

        // Limpiar enemigos anteriores
        for (Enemigo enemigo : enemigos) {
            escenario.remove(enemigo);
        }
        enemigos.clear();

        // Colocar jugador centrado abajo y añadir 1 enemigo inicial
        int jugadorX = Math.max(0, (anchoActual - jugador.getWidth()) / 2);
        int jugadorY = Math.max(0, altoActual - 80);
        jugador.setLocation(jugadorX, jugadorY);

        int enemigoX = Math.min(100, Math.max(0, anchoActual - 60));
        int enemigoY = Math.min(80, Math.max(0, altoActual - 60));
        Enemigo enemigoInicial = new Enemigo(enemigoX, enemigoY);
        enemigos.add(enemigoInicial);
        escenario.add(enemigoInicial);

        activarBotonesMovimiento(true);
        repaint();

        temporizador.start();
    }

    private void mostrarInicio() {
        temporizador.stop();
        activarBotonesMovimiento(false);

        remove(escenario);
        remove(panelGameOver);
        add(panelInicio, BorderLayout.CENTER);

        // En la pantalla de inicio se vuelve a permitir redimensionar
        setResizable(true);
        revalidate();
        repaint();
    }

    private void agregarNuevoEnemigo() {
        int anchoEscenario = escenario.getWidth() > 0 ? escenario.getWidth() : ANCHO;
        int altoEscenario = escenario.getHeight() > 0 ? escenario.getHeight() : ALTO;

        Enemigo nuevo = new Enemigo(0, 0);
        int maxX = Math.max(1, anchoEscenario - nuevo.getWidth());
        int maxY = Math.max(1, altoEscenario - nuevo.getHeight());

        // Buscar una posición aleatoria que no aparezca encima del jugador
        for (int intento = 0; intento < 20; intento++) {
            int x = aleatorio.nextInt(maxX);
            int y = aleatorio.nextInt(maxY);
            nuevo.setLocation(x, y);
            if (!nuevo.colisionaCon(jugador)) {
                break;
            }
        }

        enemigos.add(nuevo);
        escenario.add(nuevo);
        escenario.repaint();
    }

    private void actualizarJuego() {
        for (Enemigo enemigo : enemigos) {
            enemigo.moverAutomaticamente(escenario.getWidth(), escenario.getHeight());
        }

        // 50 actualizaciones de 20 ms equivalen a 1 segundo (1000 ms)
        contadorTicks++;
        if (contadorTicks >= 50) {
            contadorTicks = 0;
            segundos++;
            etiquetaTiempo.setText("Tiempo: " + segundos + " s");

            // Cada 10 segundos aparece un enemigo nuevo
            if (segundos % 10 == 0) {
                agregarNuevoEnemigo();
            }
        }

        comprobarColisiones();
    }

    private void comprobarColisiones() {
        for (Enemigo enemigo : enemigos) {
            if (jugador.colisionaCon(enemigo)) {
                mostrarGameOver();
                break;
            }
        }
    }

    private void mostrarGameOver() {
        temporizador.stop();
        activarBotonesMovimiento(false);

        remove(escenario);
        add(panelGameOver, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void activarBotonesMovimiento(boolean activo) {
        btnIzquierda.setEnabled(activo);
        btnDerecha.setEnabled(activo);
        btnArriba.setEnabled(activo);
        btnAbajo.setEnabled(activo);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RunAndHide());
    }
}
