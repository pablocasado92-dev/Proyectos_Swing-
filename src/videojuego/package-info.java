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
