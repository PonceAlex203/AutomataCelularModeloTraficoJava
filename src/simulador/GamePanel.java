package simulador;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class GamePanel extends JPanel {
    private Simulador simulador;
    private boolean isSimulando = false;
    private BufferedImage[] imgsAutos = new BufferedImage[3];
    private BufferedImage imgSemaforos;
    private BufferedImage imgBrujula;
    
    private int mouseX = 0, mouseY = 0;

    public GamePanel(Simulador simulador) {
        this.simulador = simulador;
        this.setBackground(new Color(34, 139, 34)); // Césped
        
        try {
            imgsAutos[0] = ImageIO.read(new File("auto_rojo.png"));
            imgsAutos[1] = ImageIO.read(new File("auto_azul.png"));
            imgsAutos[2] = ImageIO.read(new File("auto_verde.png"));
            
            imgSemaforos = ImageIO.read(new File("Semaforos.png"));
            imgBrujula = ImageIO.read(new File("brujula.png"));
        } catch (IOException e) {
            System.err.println("Error cargando imagenes: " + e.getMessage());
        }

        this.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });
    }

    public void setSimulando(boolean sim) {
        this.isSimulando = sim;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        simulador.iniciarSimulacion(isSimulando, g2d, imgsAutos, mouseX, mouseY, imgSemaforos);
        
        if (imgBrujula != null) {
            g2d.drawImage(imgBrujula, getWidth() - 120, 20, 100, 100, null);
        }

        if (simulador.infoAutos != null && !simulador.infoAutos.isEmpty()) {
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(10, 10, 220, 110);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            
            String[] lines = simulador.infoAutos.split("\n");
            int yy = 30;
            for (String line : lines) {
                g2d.drawString(line, 20, yy);
                yy += 20;
            }
        }
    }
}
