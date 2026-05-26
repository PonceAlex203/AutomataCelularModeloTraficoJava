package simulador;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class MainFrame extends JFrame {
    private Simulador simulador;
    private GamePanel gamePanel;
    private Timer timer;

    public MainFrame() {
        super("Simulador de Tráfico Vehicular Pro (Java)");
        this.setSize(900, 700);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        simulador = new Simulador();
        gamePanel = new GamePanel(simulador);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton btnIniciar = new JButton("Iniciar Simulación");
        JButton btnDetener = new JButton("Detener Simulación");
        btnDetener.setEnabled(false);

        String[] nivelesStr = {"Trafico Bajo", "Trafico Medio", "Trafico Alto", "Tráfico Caótico"};
        JComboBox<String> cbNivel = new JComboBox<>(nivelesStr);
        
        JSlider sliderVelocidad = new JSlider(1, 60, 16); // delay (16ms = ~60FPS)
        
        controlPanel.add(btnIniciar);
        controlPanel.add(btnDetener);
        controlPanel.add(new JLabel("Nivel de Tráfico:"));
        controlPanel.add(cbNivel);
        controlPanel.add(new JLabel("FPS (Delay menor es más rápido):"));
        controlPanel.add(sliderVelocidad);

        this.add(controlPanel, BorderLayout.NORTH);
        this.add(gamePanel, BorderLayout.CENTER);

        timer = new Timer(16, e -> {
            gamePanel.repaint();
        });

        btnIniciar.addActionListener(e -> {
            gamePanel.setSimulando(true);
            timer.start();
            btnIniciar.setEnabled(false);
            btnDetener.setEnabled(true);
        });

        btnDetener.addActionListener(e -> {
            gamePanel.setSimulando(false);
            timer.stop();
            btnIniciar.setEnabled(true);
            btnDetener.setEnabled(false);
            gamePanel.repaint();
        });

        cbNivel.addActionListener(e -> {
            int idx = cbNivel.getSelectedIndex();
            simulador.setNivelTrafico(idx + 1);
        });

        sliderVelocidad.addChangeListener(e -> {
            timer.setDelay(sliderVelocidad.getValue());
        });
        
        timer.start(); 
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
