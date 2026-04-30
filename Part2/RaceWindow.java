import javax.swing.*;
import java.awt.*;


public class RaceWindow extends JFrame {

    private JTextArea display;
    private JButton startBtn;

    public RaceWindow() {

        this.setLayout(new BorderLayout());

        display = new JTextArea(20, 50);
        display.setFont(new Font("Monospaced", Font.PLAIN, 14));
        startBtn = new JButton("Start Race");

        this.add(new JScrollPane(display), BorderLayout.CENTER);
        this.add(startBtn, BorderLayout.SOUTH);
        this.pack();
        this.setVisible(true);
    }

    public void updateDisplay(String text) {
        display.setText(text);
    }

    public JButton getStartButton() { return startBtn; }
}