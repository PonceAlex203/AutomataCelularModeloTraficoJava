package simulador;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Semaforo {
    private int timer;
    private int duracionEstado;
    private int duracionAmarillo;
    public int x, y;
    public EstadoSemaforo estadoActual;
    public Direccion sentido;

    public Semaforo(int xx, int yy, Direccion s) {
        this.x = xx;
        this.y = yy;
        this.estadoActual = EstadoSemaforo.Verde;
        this.timer = 0;
        this.duracionEstado = 50;
        this.duracionAmarillo = 20;
        this.sentido = s;
    }

    public int getDuracionEstado() {
        return duracionEstado;
    }

    public Point getPosicion() {
        return new Point(x, y);
    }

    public Direccion getDireccion() {
        return sentido;
    }

    public void cambiar() {
        timer++;

        if (estadoActual == EstadoSemaforo.Verde) {
            if (timer >= duracionEstado) {
                estadoActual = EstadoSemaforo.Amarillo;
                timer = 0;
            }
        } else if (estadoActual == EstadoSemaforo.Amarillo) {
            if (timer >= duracionAmarillo) {
                estadoActual = EstadoSemaforo.Rojo;
                timer = 0;
            }
        } else if (estadoActual == EstadoSemaforo.Rojo) {
            if (timer >= (duracionEstado + duracionAmarillo)) {
                estadoActual = EstadoSemaforo.Verde;
                timer = 0;
            }
        }
    }

    public void setEstado(EstadoSemaforo e) {
        estadoActual = e;
        timer = 0;
    }

    public void dibujar(Graphics2D g, BufferedImage fig) {
        if (fig == null) return; // Prevenir NullPointerException
        
        int xx = 0;
        switch (estadoActual) {
            case Verde: xx = 0; break;
            case Amarillo: xx = 125; break;
            case Rojo: xx = 125 * 2; break;
        }

        // Save original transform
        AffineTransform old = g.getTransform();

        float cx = x + 25 / 2.0f;
        float cy = y + 60 / 2.0f;
        g.translate(cx, cy);

        int angulo = 0;
        switch (sentido) {
            case Norte: angulo = 0; break;
            case Sur: angulo = 180; break;
            case Este: angulo = 90; break;
            case Oeste: angulo = -90; break;
        }

        g.rotate(Math.toRadians(angulo));
        g.translate(-cx, -cy);

        // draw sprite
        g.drawImage(fig, x, y, x + 25, y + 60, xx, 0, xx + 120, fig.getHeight(), null);

        // Restore original transform
        g.setTransform(old);
    }
}
