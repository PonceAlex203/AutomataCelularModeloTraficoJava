package simulador;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;

public class Carril {
    public static final int ALTO_AUTO = 40;
    public static final int ANCHO_AUTO = 40;

    private int x, y;
    private int ancho;
    private int alto;
    private Direccion sentido;
    private Semaforo semaforo;

    public Carril(Direccion s, int xx, int yy, int alt, int anch, Semaforo sem) {
        this.sentido = s;
        this.x = xx;
        this.y = yy;
        this.ancho = anch;
        this.alto = alt;
        this.semaforo = sem;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getAncho() { return ancho; }
    public int getLargo() { return alto; }
    public Direccion getSentido() { return sentido; }

    public int getXCentro() {
        return x + (ancho - ANCHO_AUTO) / 2;
    }

    public int getYCentro() {
        return y + (alto - ALTO_AUTO) / 2;
    }

    public int getXOrigen() {
        if (sentido == Direccion.Este) return -50;
        if (sentido == Direccion.Oeste) return 900;
        return getXCentro();
    }

    public int getYOrigen() {
        if (sentido == Direccion.Norte) return 700;
        if (sentido == Direccion.Sur) return -50;
        return getYCentro();
    }

    public int getLineaStop() {
        if (sentido == Direccion.Norte) return semaforo.y + 205;
        if (sentido == Direccion.Sur) return semaforo.y - 155;
        if (sentido == Direccion.Este) return semaforo.x - 155;
        if (sentido == Direccion.Oeste) return semaforo.x  + 190;
        return 0;
    }

    public Semaforo getSemaforo() { return semaforo; }

    public void dibujar(Graphics2D g) {
        // Asfalto
        g.setColor(new Color(50, 50, 50)); 
        g.fillRect(x, y, ancho, alto);

        // Líneas punteadas centrales o laterales (dependiendo del sentido)
        Stroke oldStroke = g.getStroke();
        float[] dash1 = {10.0f};
        BasicStroke dashed = new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash1, 0.0f);
        g.setStroke(dashed);
        g.setColor(Color.WHITE);

        if (sentido == Direccion.Norte || sentido == Direccion.Sur) {
            g.drawLine(x, y, x, y + alto);
            g.drawLine(x + ancho, y, x + ancho, y + alto);
        } else {
            g.drawLine(x, y, x + ancho, y);
            g.drawLine(x, y + alto, x + ancho, y + alto);
        }
        
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(4.0f));

        // Línea de parada del semáforo
        if (sentido == Direccion.Norte) 
            g.drawLine(x, semaforo.y + 230, x + ancho, semaforo.y + 230);
        else if (sentido == Direccion.Sur) 
            g.drawLine(x, semaforo.y - 165, x + ancho, semaforo.y - 165);
        else if (sentido == Direccion.Este) 
            g.drawLine(semaforo.x - 180, y, semaforo.x - 180, y + alto);
        else if (sentido == Direccion.Oeste) 
            g.drawLine(semaforo.x + 205, y, semaforo.x + 205, y + alto);
        g.setStroke(oldStroke);
    }
}
