package simulador;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Simulador {
    private int tiempo;
    private int nivelTrafico;
    private List<Auto> carros;
    private List<Carril> carriles;
    private List<Semaforo> semaforos;

    public String infoAutos = "";
    private static Random rand = new Random();

    public Simulador() {
        nivelTrafico = 1;
        tiempo = 0;

        semaforos = new ArrayList<>();
        Semaforo semNorte = new Semaforo(345, 135, Direccion.Norte);
        semaforos.add(semNorte);
        semNorte.cambiar();
        
        Semaforo semEste = new Semaforo(550, 160, Direccion.Este);
        semaforos.add(semEste);
        semEste.cambiar();
        
        Semaforo semSur = new Semaforo(540, 360, Direccion.Sur);
        semaforos.add(semSur);
        semSur.cambiar();
        
        Semaforo semOeste = new Semaforo(335, 345, Direccion.Oeste);
        semaforos.add(semOeste);
        semOeste.cambiar();

        semNorte.setEstado(EstadoSemaforo.Verde);
        semSur.setEstado(EstadoSemaforo.Verde);
        semEste.setEstado(EstadoSemaforo.Rojo);
        semOeste.setEstado(EstadoSemaforo.Rojo);

        carriles = new ArrayList<>();
        Carril carrilNorte = new Carril(Direccion.Norte, 375, 0, 600, Carril.ANCHO_AUTO + 20, semNorte);
        carriles.add(carrilNorte);
        
        Carril carrilSur = new Carril(Direccion.Sur, 475, 0, 600, Carril.ANCHO_AUTO + 20, semSur);
        carriles.add(carrilSur);
        
        Carril carrilEste = new Carril(Direccion.Este, 150, 200, Carril.ANCHO_AUTO + 20, 600, semEste);
        carriles.add(carrilEste);
        
        Carril carrilOeste = new Carril(Direccion.Oeste, 150, 300, Carril.ANCHO_AUTO + 20, 600, semOeste);
        carriles.add(carrilOeste);

        carros = new ArrayList<>();
    }

    public void iniciarSimulacion(boolean inicio, Graphics2D g, BufferedImage[] imgsAutos, int mX, int mY, BufferedImage imgSemaforo) {
        tiempo++;
        this.dibujar(g, imgsAutos, imgSemaforo);

        if (inicio) {
            if (tiempo % 3 == 0) {
                for (Semaforo sem : semaforos) {
                    sem.cambiar();
                }
            }

            infoAutos = "";
            for (int i = 0; i < carros.size(); i++) {
                Auto auto = carros.get(i);
                auto.setAutosCercanos(carros);
                auto.tomarDecision();
                auto.mover();

                if (auto.isHover(mX, mY)) {
                    infoAutos = auto.getInfo();
                }

                if (auto.x < -100 || auto.x > 900 || auto.y < -100 || auto.y > 900) {
                    carros.remove(i);
                    i--;
                }
            }

            int intervalo = 80;
            if (nivelTrafico == 1) intervalo = 120;
            if (nivelTrafico == 2) intervalo = 80;
            if (nivelTrafico == 3) intervalo = 40;
            if (nivelTrafico == 4) intervalo = 20;

            for (Carril carril : carriles) {
                if (tiempo % intervalo == 0) {
                    int posicionX = carril.getXOrigen();
                    int posicionY = carril.getYOrigen();

                    if (!autoAqui(posicionX, posicionY)) {
                        Auto a = new Auto(carril);

                        if (rand.nextInt(100) < 50)
                            a.setMotor(new Motor(1, 2, 3, 4, 5));
                        else
                            a.setMotor(new Motor(1.5, 2.5, 4, 5, 7.5));

                        carros.add(a);
                    }
                }
            }
        }
    }

    private boolean autoAqui(int x, int y) {
        for (Auto a : carros) {
            if (Math.abs(a.x - x) < Carril.ANCHO_AUTO * 2 && Math.abs(a.y - y) < Carril.ALTO_AUTO * 2) {
                return true;
            }
        }
        return false;
    }

    public void setNivelTrafico(int nivel) {
        this.nivelTrafico = nivel;
    }

    public void dibujar(Graphics2D g, BufferedImage[] imgsAutos, BufferedImage imgSemaforo) {
        for (Carril c : carriles) c.dibujar(g);
        for (Semaforo s : semaforos) s.dibujar(g, imgSemaforo);
        for (Auto a : carros) a.dibujar(g, imgsAutos);
    }
}
