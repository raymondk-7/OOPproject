import javax.swing.*;
import java.awt.*;


public class RaceWindow extends JFrame {

    private JTextArea display;
    private JButton startBtn;

    public RaceWindow() {

        this.setLayout(new BorderLayout());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        display = new JTextArea(20, 50);

        display.setBackground(new Color(40, 44, 52));        // Background color
        display.setForeground(Color.WHITE);        // "Matrix" style green text
        display.setCaretColor(Color.WHITE);        // The blinking cursor color

        display.setFont(new Font("Monospaced", Font.PLAIN, 18));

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