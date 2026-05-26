package simulador;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

public class Auto {
    public double x, y;
    public double velocidad;
    public int tiempo;
    public int marcha;
    public int color;
    public Motor motor;
    public int angulo;
    public int anguloObjetivo;
    public Direccion direccion;
    public boolean estado; // false = estacionado, true = andando
    public List<Auto> autosCercanos;
    public Carril carrilActual;
    public double distanciaSemaforo;

    private static Random rand = new Random();

    public Auto(Carril carril) {
        this.direccion = carril.getSentido();
        this.x = carril.getXOrigen();
        this.y = carril.getYOrigen();

        this.velocidad = 0.0;
        this.tiempo = 0;
        this.marcha = 0;
        this.color = rand.nextInt(3); // 0=rojo, 1=azul, 2=verde
        
        if (direccion == Direccion.Este) angulo = 0;
        else if (direccion == Direccion.Sur) angulo = 90;
        else if (direccion == Direccion.Oeste) angulo = 180;
        else if (direccion == Direccion.Norte) angulo = 270;

        this.anguloObjetivo = 0;
        this.estado = false;
        this.carrilActual = carril;
    }

    public void setMotor(Motor m) { this.motor = m; }
    
    public void setAutosCercanos(List<Auto> cercanos) { this.autosCercanos = cercanos; }

    public void setPosicion(double xx, double yy) {
        this.x = xx;
        this.y = yy;
    }

    public Point getPosicion() { return new Point((int)x, (int)y); }

    public String getInfo() {
        String estadoTxt = (!estado) ? "Estacionado" : "Andando";
        String direccionTxt = direccion.toString();
        
        String colorTxt = "";
        switch (color) {
            case 0: colorTxt = "Rojo"; break;
            case 1: colorTxt = "Azul"; break;
            case 2: colorTxt = "Verde"; break;
        }

        return String.format("Color: %s\nEstado: %s\nVelocidad: %.1f km/h\nDireccion: %s\n", colorTxt, estadoTxt, velocidad * 10, direccionTxt);
    }

    public boolean estaAdelante(Auto a) {
        switch (this.direccion) {
            case Norte: return a.y < this.y;
            case Sur: return a.y > this.y;
            case Este: return a.x > this.x;
            case Oeste: return a.x < this.x;
        }
        return false;
    }

    public double calcularDistancia(Auto a) {
        double distCentro = Math.sqrt(Math.pow(this.x - a.x, 2) + Math.pow(this.y - a.y, 2));
        double largoAuto = Carril.ALTO_AUTO; 
        return distCentro - largoAuto;
    }

    public void tomarDecision() {
        tiempo++;

        int lineaStop = carrilActual.getLineaStop();

        // CORRECCIÓN 1: Calcular distancia desde la PARTE DELANTERA del auto hasta la línea de stop
        // (no desde el centro, como estaba implícitamente)
        switch (direccion) {
            case Norte: 
                // El frente del auto es su borde superior (y)
                distanciaSemaforo = y - lineaStop;
                break;
            case Sur: 
                // El frente del auto es su borde inferior (y + alto)
                distanciaSemaforo = lineaStop - (y + Carril.ALTO_AUTO);
                break;
            case Este: 
                // El frente del auto es su borde derecho (x + ancho)
                distanciaSemaforo = lineaStop - (x + Carril.ANCHO_AUTO);
                break;
            case Oeste: 
                // El frente del auto es su borde izquierdo (x)
                distanciaSemaforo = x - lineaStop;
                break;
        }

        // CORRECCIÓN 2: Aumentar el rango de detección del semáforo y hacer más estricta la parada
        // El auto "ve" el semáforo cuando está a menos de 250 píxeles (antes era 200)
        boolean enRangoSemaforo = (distanciaSemaforo > -10 && distanciaSemaforo < 250);

        double distanciaAutoAdelante = 9999;
        if (autosCercanos != null && !autosCercanos.isEmpty()) {
            for (Auto otro : autosCercanos) {
                if (otro != this && this.carrilActual == otro.carrilActual && estaAdelante(otro)) {
                    double d = calcularDistancia(otro);
                    if (d < distanciaAutoAdelante) {
                        distanciaAutoAdelante = d;
                    }
                }
            }
        }

        // Distancias de frenado más realistas
        double lookAhead = this.velocidad * 15 + 30;   // Distancia de precaución
        double emergencyStop = this.velocidad * 6 + 15; // Distancia de frenado de emergencia

        // CORRECCIÓN 3: Frenar antes de la línea de stop, no después
        // Si hay un auto adelante
        if (distanciaAutoAdelante < lookAhead) {
            if (distanciaAutoAdelante <= emergencyStop) {
                this.motor.frenarFuerte();
                // Frenar completamente si está a punto de chocar
                if (distanciaAutoAdelante < 8) this.velocidad = 0; 
            } else {
                this.motor.frenar(this.marcha);
            }
            if (this.marcha > 0 && tiempo % 5 == 0) this.marcha--;
            
        } 
        // CORRECCIÓN 4: Lógica mejorada para semáforo ROJO (detenerse ANTES de la línea)
        else if (enRangoSemaforo && carrilActual.getSemaforo().estadoActual == EstadoSemaforo.Rojo) {
            // Si está muy cerca de la línea de stop (menos de 5 píxeles), detenerlo completamente
            if (distanciaSemaforo <= 5) {
                this.velocidad = 0;
                this.motor.frenarFuerte();
            }
            // Si está en zona de frenado de emergencia (antes de la línea)
            else if (distanciaSemaforo <= emergencyStop) {
                this.motor.frenarFuerte();
                // Si ya está casi llegando, forzar velocidad 0 para evitar pasarse
                if (distanciaSemaforo < 10) this.velocidad = 0;
            }
            // Si está en zona de precaución
            else if (distanciaSemaforo < lookAhead) {
                this.motor.frenar(this.marcha);
                if (this.marcha > 0 && tiempo % 5 == 0) this.marcha--;
            }
            // Si está lejos del semáforo rojo, puede seguir acelerando normalmente
            else {
                if (this.tiempo % 10 == 0 && this.marcha < 5) this.marcha++;
                this.motor.acelerar(this.marcha);
            }
        } 
        // CORRECCIÓN 5: Lógica para semáforo AMARILLO - debe frenar si está cerca, no acelerar
        else if (enRangoSemaforo && carrilActual.getSemaforo().estadoActual == EstadoSemaforo.Amarillo) {
            // En amarillo, el auto debe detenerse si está a una distancia razonable
            // para no cruzarse cuando ya viene el rojo
            if (distanciaSemaforo <= 5) {
                this.velocidad = 0;
                this.motor.frenarFuerte();
            }
            else if (distanciaSemaforo <= emergencyStop + 10) {
                this.motor.frenarFuerte();
                if (distanciaSemaforo < 15) this.velocidad = 0;
            }
            else if (distanciaSemaforo < lookAhead + 20) {
                this.motor.frenar(this.marcha);
                if (this.marcha > 0 && tiempo % 5 == 0) this.marcha--;
            }
            else {
                // Si está lejos del amarillo, puede pasar (pero con precaución)
                if (this.tiempo % 10 == 0 && this.marcha < 5) this.marcha++;
                this.motor.acelerar(this.marcha);
            }
        } 
        // Semáforo VERDE o sin semáforo cerca -> comportamiento normal
        else {
            if (this.tiempo % 10 == 0 && this.marcha < 5) {
                this.marcha++;
            }
            this.motor.acelerar(this.marcha);
        }

        // CORRECCIÓN 6: Evitar que el auto se pase de la línea de stop en rojo/amarillo
        // Si está en rojo o amarillo y ya pasó la línea (distancia negativa), detenerlo inmediatamente
        if (carrilActual.getSemaforo().estadoActual != EstadoSemaforo.Verde) {
            if (distanciaSemaforo < -2) {  // Si ya pasó la línea
                this.velocidad = 0;
            }
        }

        this.velocidad = this.motor.getVelocidad();
        this.estado = this.velocidad > 0;
    }

    public void mover() {
        float radianes = (float) (angulo * Math.PI / 180.0f);
        x += (velocidad * Math.cos(radianes));
        y += (velocidad * Math.sin(radianes));
    }

    public void dibujar(Graphics2D g, BufferedImage[] imgsAutos) {
        BufferedImage img = null;
        if (imgsAutos != null && imgsAutos.length > color) {
            img = imgsAutos[color];
        }

        AffineTransform old = g.getTransform();

        float cx = (float) (x + Carril.ANCHO_AUTO / 2.0f);
        float cy = (float) (y + Carril.ALTO_AUTO / 2.0f);
        g.translate(cx, cy);
        
        int anguloVisual = angulo + 90;
        
        g.rotate(Math.toRadians(anguloVisual));
        g.translate(-cx, -cy);

        if (img != null) {
            g.drawImage(img, (int)x, (int)y, Carril.ANCHO_AUTO, Carril.ALTO_AUTO, null);
        } else {
            g.setColor(Color.RED);
            g.fillRect((int)x, (int)y, Carril.ANCHO_AUTO, Carril.ALTO_AUTO);
        }
        
        g.setTransform(old);
    }

    public boolean isHover(int mouseX, int mouseY) {
        return (mouseX >= x && mouseX <= (x + Carril.ANCHO_AUTO) &&
                mouseY >= y && mouseY <= (y + Carril.ALTO_AUTO));
    }
}