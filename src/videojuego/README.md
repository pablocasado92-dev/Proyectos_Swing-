# Guía Didáctica: Cómo Construir el Videojuego *Run and Hide* con Java Swing

Este documento explica paso a paso cómo está construido el videojuego **`RunAndHide`** y cómo funciona internamente cada herramienta de **Java Swing** utilizada. El objetivo es entender para qué sirve cada componente gráfico, cómo se organizan los paneles (*Layouts*), cómo funciona la animación con `Timer` y por qué está escrita cada línea de código.

---

## Arquitectura General del Juego

El proyecto se divide en **4 clases** independientes dentro del paquete `videojuego`:

1. **`Personaje`** (`extends JLabel`): Clase base que representa cualquier cuadrado en pantalla (color, posición, tamaño, movimiento y colisión).
2. **`Jugador`** (`extends Personaje`): El cuadrado rojo (`25x25`) controlado mediante los botones de dirección.
3. **`Enemigo`** (`extends Personaje`): Los cuadrados azules (`50x50`) que se mueven solos en distintas diagonales y rebotan en las paredes.
4. **`RunAndHide`** (`extends JFrame`): La ventana principal que une las pantallas (*Inicio*, *Juego* y *Game Over*), los botones de control y el reloj del juego (`javax.swing.Timer`).

---

## Paso 1: Crear los Personajes heredando de `JLabel`

En Swing no existe un componente llamado "Personaje" o "Cuadrado". Sin embargo, cualquier etiqueta **`JLabel`** es un área rectangular que sabe colocarse en unas coordenadas `(x, y)` con un tamaño `(ancho, alto)`.

### ¿Por qué heredamos de `JLabel`?
- Porque al escribir `public class Personaje extends JLabel`, nuestra clase hereda automáticamente todos los métodos de posicionamiento de Swing:
  - `setBounds(x, y, ancho, alto)`: define la posición inicial y el tamaño en píxeles.
  - `getX()`, `getY()`, `getWidth()`, `getHeight()`: nos dicen en todo momento dónde está el cuadrado y cuánto mide.
  - `setLocation(nuevoX, nuevoY)`: mueve el componente a otra coordenada de la pantalla.
  - `getBounds()`: devuelve un objeto `Rectangle` con el área que ocupa el personaje, lo que permite detectar choques con `.intersects(...)`.
- **Detalle clave de Swing (`setOpaque(true)`)**: Por defecto, un `JLabel` tiene el fondo transparente. Si solo llamamos a `setBackground(color)`, no se verá ningún color. Es obligatorio llamar antes a `setOpaque(true)` para que Swing pinte el relleno del cuadrado.

---

### 1.1. Código completo comentado de `Personaje.java`

```java
package videojuego; // Indica que esta clase pertenece al paquete (carpeta) videojuego

import javax.swing.*; // Importa los componentes de Swing (como JLabel)
import java.awt.*;    // Importa clases gráficas básicas (como Color y Rectangle)

// Personaje hereda de JLabel para poder añadirse a un panel y pintarse como un cuadrado
public class Personaje extends JLabel {

    // Velocidad base de desplazamiento (protected permite que Jugador y Enemigo la usen directamente)
    protected int velocidad = 5;

    // Constructor: recibe el color del cuadrado, su posición inicial (x, y) y su tamaño (ancho, alto)
    public Personaje(Color color, int x, int y, int ancho, int alto) {
        super(); // Llama al constructor vacío de la clase padre (JLabel)

        // Hace que la etiqueta no sea transparente para que se vea su color de fondo
        setOpaque(true);

        // Asigna el color de relleno del cuadrado (ej. rojo para el jugador, azul para el enemigo)
        setBackground(color);

        // Coloca el componente en la coordenada (x, y) con las dimensiones (ancho, alto)
        setBounds(x, y, ancho, alto);
    }

    // Desplaza el personaje sumando 'dx' píxeles en horizontal y 'dy' píxeles en vertical
    public void mover(int dx, int dy) {
        // getX() y getY() leen la posición actual; setLocation() actualiza a la nueva posición
        setLocation(getX() + dx, getY() + dy);
    }

    // Comprueba si este personaje está tocando a otro personaje
    public boolean colisionaCon(Personaje otro) {
        // getBounds() devuelve el rectángulo (x, y, ancho, alto) de cada personaje
        // intersects() devuelve true si ambos rectángulos se solapan en algún punto
        return getBounds().intersects(otro.getBounds());
    }
}
```

---

### 1.2. Código completo comentado de `Jugador.java`

El jugador hereda de `Personaje`, fija su color en **rojo (`Color.RED`)** y su tamaño en **`25x25` píxeles** (la mitad que el enemigo). Además, controla que al pulsar los botones nunca se salga por fuera de los bordes del escenario usando `Math.max` y `Math.min`.

```java
package videojuego; // Mismo paquete para que pueda ver la clase Personaje

import java.awt.*; // Necesario para usar la constante Color.RED

// Jugador hereda todos los atributos y métodos de Personaje (y por tanto también de JLabel)
public class Jugador extends Personaje {

    // Constructor del jugador: solo pide la posición inicial (x, y)
    public Jugador(int x, int y) {
        // Llama al constructor de Personaje pasándole Color.RED y tamaño 25x25 (mitad del enemigo)
        super(Color.RED, x, y, 25, 25);
    }

    // Mueve el jugador hacia la izquierda sin salirse del borde izquierdo (x = 0)
    public void moverIzquierda() {
        // Resta (velocidad * 4 = 20 píxeles) a la X actual, pero Math.max impide que baje de 0
        int nuevoX = Math.max(0, getX() - velocidad * 4);
        // Actualiza la posición cambiando X y manteniendo la misma Y
        setLocation(nuevoX, getY());
    }

    // Mueve el jugador hacia la derecha sin salirse del ancho del escenario
    public void moverDerecha(int anchoPanel) {
        // La coordenada X máxima permitida es el ancho del panel menos el ancho del propio jugador
        int maxX = Math.max(0, anchoPanel - getWidth());
        // Suma 20 píxeles a X, pero Math.min impide que supere el borde derecho (maxX)
        int nuevoX = Math.min(maxX, getX() + velocidad * 4);
        // Mueve el jugador a la nueva X mantendo su Y actual
        setLocation(nuevoX, getY());
    }

    // Mueve el jugador hacia arriba sin salirse del borde superior (y = 0)
    public void moverArriba() {
        // En Swing, Y = 0 está arriba del todo, así que subir significa restar a Y
        int nuevoY = Math.max(0, getY() - velocidad * 4);
        // Mantiene la misma X y aplica la nueva Y
        setLocation(getX(), nuevoY);
    }

    // Mueve el jugador hacia abajo sin salirse del borde inferior del escenario
    public void moverAbajo(int altoPanel) {
        // En Swing, Y crece hacia abajo; el límite es el alto del panel menos el alto del jugador
        int maxY = Math.max(0, altoPanel - getHeight());
        // Suma 20 píxeles a Y sin pasar de maxY
        int nuevoY = Math.min(maxY, getY() + velocidad * 4);
        // Mantiene la misma X y aplica la nueva Y
        setLocation(getX(), nuevoY);
    }
}
```

---

### 1.3. Código completo comentado de `Enemigo.java`

Cada enemigo hereda de `Personaje`, mide **`50x50` píxeles** y al crearse elige al azar su velocidad (`2`, `3` o `4` píxeles por fotograma) y su sentido (`+` o `-`) tanto en horizontal (`dx`) como en vertical (`dy`). Cuando toca una pared del escenario, invierte el signo de `dx` o `dy` para rebotar.

```java
package videojuego; // Paquete del proyecto

import java.awt.*;       // Para usar Color.CYAN
import java.util.Random; // Para generar velocidades y direcciones aleatorias

// Enemigo también hereda de Personaje
public class Enemigo extends Personaje {

    // Generador de números aleatorios compartido para elegir velocidad y dirección al nacer
    private static final Random ALEATORIO = new Random();

    // Cuántos píxeles se mueve el enemigo en horizontal (dx) y en vertical (dy) en cada paso
    private int dx;
    private int dy;

    // Constructor: crea un enemigo de 50x50 en la posición (x, y) con una dirección aleatoria
    public Enemigo(int x, int y) {
        // Llama al constructor de Personaje con color azul claro (CYAN) y tamaño 50x50
        super(Color.CYAN, x, y, 50, 50);

        // nextInt(3) da 0, 1 o 2; al sumar 2 obtenemos una velocidad de 2, 3 o 4 píxeles
        int velX = ALEATORIO.nextInt(3) + 2;
        int velY = ALEATORIO.nextInt(3) + 2;

        // nextBoolean() decide al 50% si empieza moviéndose en sentido positivo (+) o negativo (-)
        dx = ALEATORIO.nextBoolean() ? velX : -velX;
        dy = ALEATORIO.nextBoolean() ? velY : -velY;
    }

    // Mueve al enemigo un paso y comprueba si debe rebotar contra las paredes del escenario
    public void moverAutomaticamente(int ancho, int alto) {
        // Avanza sumando dx a X y dy a Y (método heredado de Personaje)
        mover(dx, dy);

        // Si toca o sobrepasa la pared izquierda (<= 0) o la pared derecha (>= ancho)
        if (getX() <= 0 || getX() + getWidth() >= ancho) {
            dx = -dx; // Invierte el sentido horizontal para que rebote
        }

        // Si toca o sobrepasa el techo (<= 0) o el suelo (>= alto)
        if (getY() <= 0 || getY() + getHeight() >= alto) {
            dy = -dy; // Invierte el sentido vertical para que rebote
        }
    }
}
```

---

## Paso 2: Diseñar la Ventana y los *Layouts* en Swing

La clase principal `RunAndHide` hereda de **`JFrame`** (la ventana de toda aplicación Swing) y combina varios gestores de diseño (**`LayoutManager`**), cada uno elegido según lo que necesitamos colocar:

1. **`BorderLayout` (en el `JFrame` principal)**:
   - Divide la ventana en 5 zonas (`NORTH`, `SOUTH`, `CENTER`, `EAST`, `WEST`).
   - En **`NORTH`** ponemos la barra con el texto `"Tiempo: 0 s"`.
   - En **`CENTER`** colocamos la pantalla activa en cada momento (`panelInicio`, `escenario` o `panelGameOver`).
   - En **`SOUTH`** colocamos el panel con los botones de movimiento.
2. **`null` Layout (`new JPanel(null)` en el `escenario`)**:
   - Normalmente Swing coloca los componentes automáticamente. Pero en el escenario de un videojuego necesitamos libertad total para mover cuadrados píxel a píxel con `setBounds` y `setLocation`. Por eso se pasa `null` como layout del escenario.
3. **`GridLayout(2, 3, 5, 5)` (para los botones de dirección)**:
   - Crea una cuadrícula de **2 filas y 3 columnas** con `5` píxeles de separación para imitar las flechas físicas del teclado:
     - Fila 1: `[ etiqueta vacía ]` `[ ↑ ]` `[ etiqueta vacía ]`
     - Fila 2: `[ ← ]` `[ ↓ ]` `[ → ]`
4. **`GridBagLayout` + `BoxLayout` (para las pantallas de *Inicio* y *Game Over*)**:
   - `GridBagLayout` en el panel exterior centra automáticamente su contenido tanto en horizontal como en vertical aunque cambie el tamaño de la ventana.
   - `BoxLayout(..., BoxLayout.Y_AXIS)` apila el título y los botones uno debajo de otro en vertical.

---

## Paso 3: El Bucle de Juego con `javax.swing.Timer` y Cambio de Pantallas

1. **¿Por qué usamos `javax.swing.Timer` y no un bucle `while` con `Thread.sleep`?**
   - Si hiciéramos un `while (true)` o `Thread.sleep` dentro de la ventana, congelaríamos el hilo de eventos de Swing (**EDT**): la ventana dejaría de dibujarse y los botones no responderían.
   - En cambio, `new Timer(20, e -> actualizarJuego())` ejecuta el método `actualizarJuego()` cada **20 milisegundos** (50 veces por segundo) sin bloquear jamás la interfaz.
2. **Cómo contamos los segundos con el mismo `Timer`**:
   - Como el `Timer` se dispara cada `20 ms`, **50 disparos equivalen a `1000 ms` (1 segundo)** (`50 * 20 = 1000`).
   - Cada vez que `contadorTicks` llega a `50`, sumamos `1` a `segundos` y, si `segundos % 10 == 0` (cada 10 segundos), llamamos a `agregarNuevoEnemigo()`.
3. **¿Por qué llamamos a `revalidate()` y `repaint()` al cambiar de pantalla o añadir enemigos?**
   - Cuando quitamos un panel con `remove(...)` y añadimos otro con `add(...)` (por ejemplo, al pasar de `panelInicio` a `escenario` o a `panelGameOver`), hay que avisar a Swing:
     - `revalidate()`: le dice al `LayoutManager` que recalcule el tamaño y posición de los paneles nuevos.
     - `repaint()`: le pide a Swing que vuelva a pintar los gráficos en pantalla para que el cambio sea visible al instante.

---

## Paso 4: Código Completo Comentado de `RunAndHide.java`

```java
package videojuego; // Paquete donde se encuentran todas las clases del juego

import javax.swing.*;       // Importa JFrame, JPanel, JLabel, JButton, Timer, Box, BoxLayout, SwingUtilities...
import java.awt.*;          // Importa BorderLayout, GridLayout, FlowLayout, GridBagLayout, Color, Font, Dimension...
import java.util.ArrayList; // Importa ArrayList para guardar una lista dinámica de enemigos
import java.util.Random;    // Importa Random para colocar nuevos enemigos en posiciones aleatorias

// La clase principal hereda de JFrame, por lo que un objeto RunAndHide ES una ventana de escritorio
public class RunAndHide extends JFrame {

    // Los 3 paneles principales que se turnan en el centro de la ventana según el estado del juego
    private JPanel panelInicio;   // Pantalla inicial con el título y el botón "Empezar a jugar"
    private JPanel escenario;     // Pantalla negra donde se mueven el jugador y los enemigos
    private JPanel panelGameOver; // Pantalla final cuando un enemigo toca al jugador

    // Referencia al cuadrado rojo del jugador
    private Jugador jugador;

    // Lista que almacena todos los enemigos activos en la partida (empieza con 1 y sube cada 10 s)
    private ArrayList<Enemigo> enemigos = new ArrayList<>();

    // Etiqueta superior que muestra el texto "Tiempo: X s"
    private JLabel etiquetaTiempo;

    // Los 4 botones de control (los guardamos como atributos para poder activarlos/desactivarlos)
    private JButton btnIzquierda;
    private JButton btnDerecha;
    private JButton btnArriba;
    private JButton btnAbajo;

    // Variables para medir el tiempo de supervivencia
    private int segundos = 0;      // Segundos totales aguantados en la partida actual
    private int contadorTicks = 0; // Cuenta cuántas veces ha saltado el Timer de 20 ms (50 veces = 1 s)

    // Tamaño inicial por defecto para el área central del juego (600x400 píxeles)
    private final int ANCHO = 600;
    private final int ALTO = 400;

    // Generador aleatorio para decidir dónde aparecen los enemigos nuevos cada 10 segundos
    private Random aleatorio = new Random();

    // Reloj de Swing que ejecuta la animación cada 20 milisegundos
    private Timer temporizador;

    // Constructor: configura la ventana y todos sus componentes al arrancar el programa
    public RunAndHide() {
        // Título que aparece en la barra superior de la ventana del sistema operativo
        setTitle("Run and Hide");

        // Indica que el programa debe finalizar por completo cuando el usuario cierre la ventana (la 'X')
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Divide la ventana en zonas: NORTH (tiempo), CENTER (pantallas) y SOUTH (botones)
        setLayout(new BorderLayout());

        // ================= 1. CREACIÓN DEL ESCENARIO DE JUEGO =================
        // Pasamos 'null' al constructor de JPanel para desactivar el diseño automático y usar coordenadas (x, y)
        escenario = new JPanel(null);
        // Fija el tamaño inicial preferido del escenario en 600x400 píxeles
        escenario.setPreferredSize(new Dimension(ANCHO, ALTO));
        // Pinta el fondo del escenario de color negro
        escenario.setBackground(Color.BLACK);

        // Crea al jugador en su posición inicial y lo añade dentro del escenario
        jugador = new Jugador(287, 320);
        escenario.add(jugador);

        // ================= 2. CREACIÓN DE PANTALLAS DE INICIO Y GAME OVER =================
        // Llamamos a dos métodos auxiliares para construir ambos paneles y dejarlos listos en memoria
        crearPanelInicio();
        crearPanelGameOver();

        // Al abrir el programa, colocamos primero la pantalla de inicio en el centro de la ventana
        add(panelInicio, BorderLayout.CENTER);

        // ================= 3. BARRA DE INFORMACIÓN SUPERIOR (TIEMPO) =================
        // Crea la etiqueta con el texto inicial de 0 segundos
        etiquetaTiempo = new JLabel("Tiempo: 0 s");
        // Color de la letra: blanco
        etiquetaTiempo.setForeground(Color.WHITE);
        // Color del fondo de la barra: gris oscuro
        etiquetaTiempo.setBackground(Color.DARK_GRAY);
        // Obligatorio en JLabel para que se pinte el color de fondo gris oscuro
        etiquetaTiempo.setOpaque(true);
        // Fuente Arial en negrita (BOLD) de tamaño 18 puntos
        etiquetaTiempo.setFont(new Font("Arial", Font.BOLD, 18));
        // Centra el texto horizontalmente dentro de la barra superior
        etiquetaTiempo.setHorizontalAlignment(SwingConstants.CENTER);
        // Coloca esta etiqueta en la parte norte (arriba) del BorderLayout de la ventana
        add(etiquetaTiempo, BorderLayout.NORTH);

        // ================= 4. BOTONES DE MOVIMIENTO (CRUCETA EN EL SUR) =================
        // Panel contenedor con FlowLayout para que la cruceta de botones quede centrada y con su tamaño natural
        JPanel controles = new JPanel(new FlowLayout());
        // Cuadrícula de 2 filas y 3 columnas, con 5 píxeles de margen horizontal y vertical entre botones
        JPanel panelFlechas = new JPanel(new GridLayout(2, 3, 5, 5));

        // Creación de los 4 botones con las flechas como texto
        btnIzquierda = new JButton("←");
        btnDerecha = new JButton("→");
        btnArriba = new JButton("↑");
        btnAbajo = new JButton("↓");

        // Conectamos cada botón con el método correspondiente del jugador mediante expresiones lambda (e -> ...)
        btnIzquierda.addActionListener(e -> jugador.moverIzquierda());
        btnDerecha.addActionListener(e -> jugador.moverDerecha(escenario.getWidth()));
        btnArriba.addActionListener(e -> jugador.moverArriba());
        btnAbajo.addActionListener(e -> jugador.moverAbajo(escenario.getHeight()));

        // Rellenamos la Fila 1 del GridLayout: [hueco vacío] [botón Arriba] [hueco vacío]
        panelFlechas.add(new JLabel(""));
        panelFlechas.add(btnArriba);
        panelFlechas.add(new JLabel(""));

        // Rellenamos la Fila 2 del GridLayout: [botón Izquierda] [botón Abajo] [botón Derecha]
        panelFlechas.add(btnIzquierda);
        panelFlechas.add(btnAbajo);
        panelFlechas.add(btnDerecha);

        // Metemos la cuadrícula de flechas dentro del panel 'controles' y este en la zona SOUTH (abajo)
        controles.add(panelFlechas);
        add(controles, BorderLayout.SOUTH);

        // Mientras estamos en la pantalla de inicio, desactivamos los 4 botones de flecha
        activarBotonesMovimiento(false);

        // Ajusta el tamaño de la ventana automáticamente para que quepan todos sus paneles (NORTH, CENTER, SOUTH)
        pack();
        // Centra la ventana en mitad de la pantalla del ordenador
        setLocationRelativeTo(null);

        // En la pantalla de inicio permitimos que el usuario cambie el tamaño de la ventana con el ratón
        setResizable(true);

        // Preparamos el Timer para que llame a actualizarJuego() cada 20 ms (aún no llamamos a start())
        temporizador = new Timer(20, e -> actualizarJuego());

        // Hace visible la ventana en pantalla
        setVisible(true);
    }

    // Construye el panel de bienvenida con el título y el botón "Empezar a jugar"
    private void crearPanelInicio() {
        panelInicio = new JPanel();
        panelInicio.setPreferredSize(new Dimension(ANCHO, ALTO));
        panelInicio.setBackground(Color.BLACK);
        // GridBagLayout sin restricciones adicionales coloca cualquier componente hijo justo en el centro
        panelInicio.setLayout(new GridBagLayout());

        // Subpanel transparente para apilar el título encima del botón en vertical
        JPanel contenido = new JPanel();
        contenido.setOpaque(false); // Transparente para que se vea el fondo negro de panelInicio
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS)); // Apilado vertical (eje Y)

        // Título grande en color blanco
        JLabel titulo = new JLabel("RUN AND HIDE");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 36));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT); // Centrado respecto al BoxLayout

        // Botón para comenzar la partida
        JButton btnEmpezar = new JButton("Empezar a jugar");
        btnEmpezar.setFont(new Font("Arial", Font.BOLD, 16));
        btnEmpezar.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Al hacer clic, ejecuta iniciarPartida()
        btnEmpezar.addActionListener(e -> iniciarPartida());

        // Añadimos el título, un espacio vertical de 20 píxeles (VerticalStrut) y el botón
        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(20));
        contenido.add(btnEmpezar);

        // Añadimos la columna centrada al panel de inicio
        panelInicio.add(contenido);
    }

    // Construye el panel de derrota con el texto "GAME OVER" y los botones "Reiniciar" y "Volver al inicio"
    private void crearPanelGameOver() {
        panelGameOver = new JPanel();
        panelGameOver.setPreferredSize(new Dimension(ANCHO, ALTO));
        panelGameOver.setBackground(Color.BLACK);
        panelGameOver.setLayout(new GridBagLayout()); // Centra el bloque de contenido

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        // Texto principal de derrota en color rojo
        JLabel textoGameOver = new JLabel("GAME OVER");
        textoGameOver.setForeground(Color.RED);
        textoGameOver.setFont(new Font("Arial", Font.BOLD, 40));
        textoGameOver.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Botón para volver a jugar inmediatamente con el tamaño de ventana actual
        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.setFont(new Font("Arial", Font.BOLD, 16));
        btnReiniciar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnReiniciar.addActionListener(e -> iniciarPartida());

        // Botón para regresar a la pantalla de inicio (donde sí se puede volver a redimensionar la ventana)
        JButton btnInicio = new JButton("Volver al inicio");
        btnInicio.setFont(new Font("Arial", Font.PLAIN, 14));
        btnInicio.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnInicio.addActionListener(e -> mostrarInicio());

        // Añadimos los elementos dejando huecos verticales entre ellos
        contenido.add(textoGameOver);
        contenido.add(Box.createVerticalStrut(20));
        contenido.add(btnReiniciar);
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(btnInicio);

        panelGameOver.add(contenido);
    }

    // Arranca o reinicia una partida pasando al escenario de juego
    private void iniciarPartida() {
        // Bloquea el tamaño de la ventana para que no se pueda redimensionar mientras se juega
        setResizable(false);

        // Pone el marcador de tiempo a cero
        segundos = 0;
        contadorTicks = 0;
        etiquetaTiempo.setText("Tiempo: 0 s");

        // Quita los paneles de inicio o game over y coloca el escenario en el centro de la ventana
        remove(panelInicio);
        remove(panelGameOver);
        add(escenario, BorderLayout.CENTER);
        // Pide al layout de la ventana que actualice el tamaño del escenario antes de leer su ancho y alto
        revalidate();

        // Obtiene las dimensiones reales del escenario (por si el usuario redimensionó la ventana en el inicio)
        int anchoActual = escenario.getWidth() > 0 ? escenario.getWidth() : ANCHO;
        int altoActual = escenario.getHeight() > 0 ? escenario.getHeight() : ALTO;

        // Elimina del escenario todos los cuadrados enemigos que hubieran quedado de una partida anterior
        for (Enemigo enemigo : enemigos) {
            escenario.remove(enemigo);
        }
        // Vacía la lista de enemigos en memoria
        enemigos.clear();

        // Coloca al jugador centrado horizontalmente en la parte baja del escenario
        int jugadorX = Math.max(0, (anchoActual - jugador.getWidth()) / 2);
        int jugadorY = Math.max(0, altoActual - 80);
        jugador.setLocation(jugadorX, jugadorY);

        // Crea el primer enemigo de la partida y lo añade tanto a la lista como al panel visual
        int enemigoX = Math.min(100, Math.max(0, anchoActual - 60));
        int enemigoY = Math.min(80, Math.max(0, altoActual - 60));
        Enemigo enemigoInicial = new Enemigo(enemigoX, enemigoY);
        enemigos.add(enemigoInicial);
        escenario.add(enemigoInicial);

        // Habilita los 4 botones de flecha y solicita repintar la ventana
        activarBotonesMovimiento(true);
        repaint();

        // Pone en marcha el Timer de 20 ms
        temporizador.start();
    }

    // Regresa a la pantalla de inicio y vuelve a permitir redimensionar la ventana
    private void mostrarInicio() {
        temporizador.stop(); // Detiene el reloj por seguridad
        activarBotonesMovimiento(false); // Desactiva las flechas

        // Cambia el panel central por panelInicio
        remove(escenario);
        remove(panelGameOver);
        add(panelInicio, BorderLayout.CENTER);

        // En la pantalla de inicio el usuario vuelve a poder cambiar el tamaño de la ventana
        setResizable(true);
        revalidate();
        repaint();
    }

    // Crea un enemigo nuevo en una posición aleatoria que no choque de entrada con el jugador
    private void agregarNuevoEnemigo() {
        int anchoEscenario = escenario.getWidth() > 0 ? escenario.getWidth() : ANCHO;
        int altoEscenario = escenario.getHeight() > 0 ? escenario.getHeight() : ALTO;

        Enemigo nuevo = new Enemigo(0, 0);
        // Límite máximo en X e Y para que el cuadrado de 50x50 quede entero dentro del escenario
        int maxX = Math.max(1, anchoEscenario - nuevo.getWidth());
        int maxY = Math.max(1, altoEscenario - nuevo.getHeight());

        // Prueba hasta 20 coordenadas al azar hasta dar con una que no esté encima del jugador
        for (int intento = 0; intento < 20; intento++) {
            int x = aleatorio.nextInt(maxX);
            int y = aleatorio.nextInt(maxY);
            nuevo.setLocation(x, y);
            if (!nuevo.colisionaCon(jugador)) {
                break; // Si no toca al jugador, nos quedamos con esta posición
            }
        }

        // Guarda el nuevo enemigo en la lista, lo añade al panel y pide repintar el escenario
        enemigos.add(nuevo);
        escenario.add(nuevo);
        escenario.repaint();
    }

    // Este método se ejecuta automáticamente cada 20 ms gracias al Timer
    private void actualizarJuego() {
        // 1. Mueve todos los enemigos que haya actualmente en la lista
        for (Enemigo enemigo : enemigos) {
            enemigo.moverAutomaticamente(escenario.getWidth(), escenario.getHeight());
        }

        // 2. Actualiza el reloj: cada 50 llamadas de 20 ms ha pasado 1 segundo (1000 ms)
        contadorTicks++;
        if (contadorTicks >= 50) {
            contadorTicks = 0;
            segundos++;
            etiquetaTiempo.setText("Tiempo: " + segundos + " s");

            // Si el segundo actual es múltiplo de 10 (10, 20, 30...), añade un enemigo más
            if (segundos % 10 == 0) {
                agregarNuevoEnemigo();
            }
        }

        // 3. Comprueba si algún enemigo ha tocado al jugador en este fotograma
        comprobarColisiones();
    }

    // Recorre todos los enemigos y si alguno se solapa con el jugador termina la partida
    private void comprobarColisiones() {
        for (Enemigo enemigo : enemigos) {
            if (jugador.colisionaCon(enemigo)) {
                mostrarGameOver();
                break; // Basta con un choque para terminar la partida
            }
        }
    }

    // Detiene la partida y cambia el escenario por la pantalla de Game Over
    private void mostrarGameOver() {
        temporizador.stop(); // Congela el movimiento de los enemigos y el contador de tiempo
        activarBotonesMovimiento(false); // Desactiva los botones de dirección

        // Quita el escenario y muestra el panel de Game Over en el centro
        remove(escenario);
        add(panelGameOver, BorderLayout.CENTER);
        revalidate(); // Recalcula el diseño con el nuevo panel
        repaint();    // Redibuja la ventana para mostrar el texto "GAME OVER"
    }

    // Activa (true) o desactiva (false) los 4 botones de movimiento a la vez
    private void activarBotonesMovimiento(boolean activo) {
        btnIzquierda.setEnabled(activo);
        btnDerecha.setEnabled(activo);
        btnArriba.setEnabled(activo);
        btnAbajo.setEnabled(activo);
    }

    // Punto de entrada del programa Java
    public static void main(String[] args) {
        // SwingUtilities.invokeLater garantiza que la ventana se cree y dibuje de forma segura
        // dentro del hilo de eventos de Swing (Event Dispatch Thread - EDT)
        SwingUtilities.invokeLater(() -> new RunAndHide());
    }
}
```

