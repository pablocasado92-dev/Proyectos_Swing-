# Run and Hide — Videojuego en Java Swing

Minijuego arcade de supervivencia desarrollado con **Java Swing**. Controlas a un cuadrado rojo (`25×25`) mediante una cruceta de botones en pantalla para esquivar a los enemigos de color cian (`50×50`) que rebotan por el escenario. Cada **10 segundos** aparece un enemigo nuevo y la partida termina si alguno te alcanza.

---

## Requisitos

- **Java Development Kit (JDK)**: JDK 17 o superior (compilado y probado con **JDK 25**, `javac 25.0.5`).
- No requiere librerías externas: utiliza únicamente las APIs estándar `javax.swing` y `java.awt`.

---

## Estructura del proyecto (`videojuego/`)

Todo el código fuente, este documento y la documentación HTML generada conviven de forma autocontenida dentro de la carpeta `videojuego/`:

```text
videojuego/
├── package-info.java   # Documentación Javadoc a nivel de paquete
├── Personaje.java      # Clase base gráfica (JLabel) con movimiento y colisión
├── Jugador.java        # Cuadrado rojo (25×25) controlado por el usuario
├── Enemigo.java        # Cuadrado cian (50×50) autónomo con rebote aleatorio
├── RunAndHide.java     # Ventana principal (JFrame), pantallas, controles y bucle Timer
├── README.md           # Documentación del proyecto y guía didáctica paso a paso
└── doc/                # Sitio HTML estático de Javadoc (100 % offline)
    ├── index.html      # Página principal de la documentación API
    └── ...
```

---

## Compilación y ejecución

Como todas las clases pertenecen a `package videojuego;`, debes compilar y ejecutar desde el **directorio padre** que contiene la carpeta `videojuego/` (por ejemplo, desde `src/` en este repositorio, o desde la carpeta donde copies `videojuego/` como proyecto aparte):

### Compilar en una carpeta de salida local (`out`)

```powershell
# Desde la carpeta padre de videojuego/
javac -encoding UTF-8 -d out videojuego/*.java
```

### Ejecutar el videojuego

```powershell
# Desde la carpeta padre de videojuego/
java -cp out videojuego.RunAndHide
```

> Si trabajas desde la raíz del repositorio `Ejercicios-Swing`, puedes compilar en `bin` y ejecutar con:
> ```powershell
> javac -encoding UTF-8 -d bin src/videojuego/*.java
> java -cp bin videojuego.RunAndHide
> ```

---

## Documentación Javadoc (`doc/index.html`)

La documentación HTML completa (incluyendo clases, constructores, atributos y métodos `private`, metadatos `@author` y `@version`, y funcionamiento **100 % offline** sin enlaces externos) ya está generada en [`doc/index.html`](doc/index.html).

### Cómo abrirla

- Abre el archivo `videojuego/doc/index.html` directamente en cualquier navegador web (doble clic o arrastrándolo al navegador).

### Cómo regenerarla

Si modificas los comentarios Javadoc del código fuente, puedes regenerar la carpeta `doc/` ejecutando el siguiente comando desde el directorio padre de `videojuego/` (por ejemplo `src/`):

```powershell
javadoc -locale es -d videojuego/doc -sourcepath . -private -author -version -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -windowtitle "Run and Hide - Documentación Javadoc" -doctitle "<h1>Run and Hide — Documentación Javadoc</h1>" videojuego
```

*(Desde la raíz del repositorio `Ejercicios-Swing`, sustituye `-d videojuego/doc -sourcepath .` por `-d src/videojuego/doc -sourcepath src`.)*

---

# Guía Didáctica: Cómo Construir el Videojuego *Run and Hide* con Java Swing

A continuación se explica paso a paso cómo está construido **`RunAndHide`** y cómo funciona internamente cada herramienta de **Java Swing** utilizada: para qué sirve cada componente gráfico, cómo se organizan los paneles (*Layouts*), cómo funciona la animación con `Timer` y qué hace cada clase del paquete.

---

## Arquitectura General del Juego

El proyecto se divide en **4 clases** independientes y un archivo descriptivo de paquete (`package-info.java`) dentro del paquete `videojuego`:

1. **`package-info.java`**: Describe el paquete `videojuego` en la portada del Javadoc generado.
2. **`Personaje`** (`extends JLabel`): Clase base que representa cualquier cuadrado en pantalla (color, posición, tamaño, movimiento y colisión).
3. **`Jugador`** (`extends Personaje`): El cuadrado rojo (`25x25`) controlado mediante los botones de dirección.
4. **`Enemigo`** (`extends Personaje`): Los cuadrados cian (`50x50`) que se mueven solos en distintas diagonales y rebotan en las paredes.
5. **`RunAndHide`** (`extends JFrame`): La ventana principal que une las pantallas (*Inicio*, *Juego* y *Game Over*), los botones de control y el reloj del juego (`javax.swing.Timer`).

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

### 1.0. Documentación de paquete: `package-info.java`

```java
/**
 * Paquete que contiene las clases del videojuego de supervivencia <strong>Run and Hide</strong>,
 * desarrollado con Java Swing.
 *
 * <p>El proyecto está organizado en cuatro clases principales independientes:</p>
 * <ul>
 *   <li>{@link videojuego.Personaje}: componente gráfico base que representa entidades rectangulares
 *       con desplazamiento relativo y detección de colisiones.</li>
 *   <li>{@link videojuego.Jugador}: entidad roja controlada por el usuario dentro de los límites
 *       del escenario.</li>
 *   <li>{@link videojuego.Enemigo}: entidad cian autónoma que se desplaza en diagonal y rebota
 *       contra las paredes del escenario.</li>
 *   <li>{@link videojuego.RunAndHide}: ventana principal ({@code JFrame}) que gestiona las pantallas
 *       de inicio, juego y derrota, los controles y el bucle de animación.</li>
 * </ul>
 *
 * @author Pablo Casado
 * @version 1.0
 */
package videojuego;
```

---

### 1.1. Código completo con Javadoc de `Personaje.java`

```java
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
```

---

### 1.2. Código completo con Javadoc de `Jugador.java`

El jugador hereda de `Personaje`, fija su color en **rojo (`Color.RED`)** y su tamaño en **`25x25` píxeles** (la mitad que el enemigo). Además, controla que al pulsar los botones nunca se salga por fuera de los bordes del escenario usando `Math.max` y `Math.min`.

```java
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
```

---

### 1.3. Código completo con Javadoc de `Enemigo.java`

Cada enemigo hereda de `Personaje`, mide **`50x50` píxeles** y al crearse elige al azar su velocidad (`2`, `3` o `4` píxeles por fotograma) y su sentido (`+` o `-`) tanto en horizontal (`dx`) como en vertical (`dy`). Cuando toca una pared del escenario, invierte el signo de `dx` o `dy` para rebotar.

```java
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

## Paso 4: Código Completo con Javadoc de `RunAndHide.java`

```java
package videojuego;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * Ventana principal y controlador general del videojuego <strong>Run and Hide</strong> en Java Swing.
 *
 * <p>Gestiona la transición entre las tres pantallas centrales ({@code panelInicio}, {@code escenario}
 * y {@code panelGameOver}), la barra superior de tiempo sobrevivido, la cruceta inferior de botones
 * direccionales, el bucle de juego mediante un {@link javax.swing.Timer} de 20 ms, la aparición
 * progresiva de nuevos enemigos cada 10 segundos y la detección de colisiones.</p>
 *
 * @author Pablo Casado
 * @version 1.0
 * @see Jugador
 * @see Enemigo
 * @see Personaje
 */
public class RunAndHide extends JFrame {

    /**
     * Panel de bienvenida que muestra el título del juego y el botón para iniciar la partida.
     */
    private JPanel panelInicio;

    /**
     * Panel central de juego con posicionamiento libre ({@code null} layout) donde se mueven
     * el jugador y los enemigos.
     */
    private JPanel escenario;

    /**
     * Panel de fin de partida mostrado al producirse una colisión, con opciones de reinicio o regreso al inicio.
     */
    private JPanel panelGameOver;

    /**
     * Instancia del jugador controlada mediante la cruceta de botones.
     */
    private Jugador jugador;

    /**
     * Lista dinámica de todos los enemigos activos en la partida actual.
     */
    private ArrayList<Enemigo> enemigos = new ArrayList<>();

    /**
     * Etiqueta superior que indica el tiempo de supervivencia acumulado en segundos.
     */
    private JLabel etiquetaTiempo;

    /**
     * Botón de control direccional para mover al jugador hacia la izquierda.
     */
    private JButton btnIzquierda;

    /**
     * Botón de control direccional para mover al jugador hacia la derecha.
     */
    private JButton btnDerecha;

    /**
     * Botón de control direccional para mover al jugador hacia arriba.
     */
    private JButton btnArriba;

    /**
     * Botón de control direccional para mover al jugador hacia abajo.
     */
    private JButton btnAbajo;

    /**
     * Segundos completos transcurridos durante la partida en curso.
     */
    private int segundos = 0;

    /**
     * Contador de ticks del temporizador de 20 ms (cada 50 ticks equivalen a 1 segundo).
     */
    private int contadorTicks = 0;

    /**
     * Anchura inicial preferida en píxeles para el área central de la ventana.
     */
    private final int ANCHO = 600;

    /**
     * Altura inicial preferida en píxeles para el área central de la ventana.
     */
    private final int ALTO = 400;

    /**
     * Generador aleatorio usado para elegir las coordenadas de aparición de nuevos enemigos.
     */
    private Random aleatorio = new Random();

    /**
     * Temporizador de Swing que ejecuta {@link #actualizarJuego()} cada 20 milisegundos.
     */
    private Timer temporizador;

    /**
     * Construye e inicializa la ventana principal del juego, configurando el diseño general,
     * las pantallas de inicio y derrota, la barra de tiempo, la cruceta de controles y el temporizador.
     */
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

    /**
     * Construye el panel de bienvenida centrado con el título del juego y el botón de inicio.
     */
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

    /**
     * Construye el panel de derrota ({@code GAME OVER}) con los botones para reiniciar la partida
     * o regresar a la pantalla principal.
     */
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

    /**
     * Prepara e inicia una partida nueva o reiniciada: bloquea el redimensionamiento de la ventana,
     * reinicia los contadores, sustituye el panel central por el escenario, limpia enemigos previos,
     * coloca al jugador y al primer enemigo, habilita los controles y arranca el temporizador.
     */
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

    /**
     * Detiene la partida activa, deshabilita los controles de dirección, vuelve a mostrar
     * la pantalla de bienvenida y habilita de nuevo el redimensionamiento de la ventana.
     */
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

    /**
     * Genera y añade un nuevo {@link Enemigo} al escenario en una coordenada aleatoria,
     * realizando hasta 20 intentos para evitar que aparezca directamente sobre el jugador.
     */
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

    /**
     * Ejecuta un fotograma del bucle principal del juego: mueve todos los enemigos, actualiza el
     * contador de segundos (añadiendo un enemigo nuevo cada 10 segundos) y comprueba colisiones.
     */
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

    /**
     * Verifica si algún enemigo activo ha colisionado con el jugador y, en tal caso,
     * finaliza la partida mostrando la pantalla de derrota.
     */
    private void comprobarColisiones() {
        for (Enemigo enemigo : enemigos) {
            if (jugador.colisionaCon(enemigo)) {
                mostrarGameOver();
                break;
            }
        }
    }

    /**
     * Detiene el temporizador, desactiva los botones de movimiento y reemplaza el escenario
     * por la pantalla de fin de partida ({@code panelGameOver}).
     */
    private void mostrarGameOver() {
        temporizador.stop();
        activarBotonesMovimiento(false);

        remove(escenario);
        add(panelGameOver, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /**
     * Habilita o deshabilita de forma conjunta los cuatro botones direccionales de la cruceta.
     *
     * @param activo {@code true} para habilitar los botones de movimiento; {@code false} para deshabilitarlos
     */
    private void activarBotonesMovimiento(boolean activo) {
        btnIzquierda.setEnabled(activo);
        btnDerecha.setEnabled(activo);
        btnArriba.setEnabled(activo);
        btnAbajo.setEnabled(activo);
    }

    /**
     * Punto de entrada de la aplicación. Inicia la ventana principal dentro del hilo de
     * despacho de eventos de Swing (EDT) mediante {@link SwingUtilities#invokeLater(Runnable)}.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RunAndHide());
    }
}
```
