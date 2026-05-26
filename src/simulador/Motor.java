package simulador;

public class Motor {
    private double[] marcha = new double[6];
    private double velocidad; 
    private int marchaActual; 

    public Motor(double v1, double v2, double v3, double v4, double v5) {
        marcha[0] = 0.0;
        marcha[1] = v1;
        marcha[2] = v2;
        marcha[3] = v3;
        marcha[4] = v4;
        marcha[5] = v5;
        velocidad = 0.0;
    }

    public void acelerar(int ma) {
        marchaActual = ma;

        if (marchaActual == 0 && velocidad > 0) {
            velocidad -= 0.1;
        } else if (marchaActual >= 1 && marchaActual <= 5 && velocidad < marcha[marchaActual]) {
            velocidad += 0.05; // Aceleración suave
        }
        if (velocidad < 0) velocidad = 0;
    }

    public void frenar(int ma) {
        marchaActual = ma;

        if (velocidad > 0) {
            velocidad -= 0.4; // Frenado más fuerte
        }
        if (velocidad < 0) velocidad = 0;
    }

    public void frenarFuerte() {
        if (velocidad > 0) {
            velocidad -= 1.2; // Frenado de emergencia
        }
        if (velocidad < 0) velocidad = 0;
    }

    public double getVelocidad() {
        return velocidad;
    }
}
