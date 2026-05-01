import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class RaceWindow extends JFrame {

    private final JTextArea display;
    private JButton startBtn;
    private JPanel playerFormPanel;

    // left and right panels above and below

    JComboBox<String> difficultyBox;
    JSpinner playerCountSpinner;

    // race mods
    JCheckBox autocorrectCB;
    JCheckBox caffeineCB;
    JCheckBox nightShiftCB;

    // restart
    private JButton restartBtn;
    private JButton quickRestartBtn;

    private final ArrayList<PlayerForm> playerForms = new ArrayList<>();


    public JComboBox<String> getDifficultyBox() {
        return difficultyBox;
    }

    public JButton getRestartButton() {
        return restartBtn;
    }

    public JButton getQuickRestartBtn() {
        return quickRestartBtn;
    }

    public int getPlayerCount() {
        return (Integer) playerCountSpinner.getValue();
    }

    // Stops changes from being made during a race.
    public void setPlayerFormsEnabled(boolean enabled) {
        for (PlayerForm pf : playerForms) {
            for (Component c : pf.getComponents()) {
                c.setEnabled(enabled);
            }
        }
    }

    public RaceWindow() {

        this.setTitle("Typing Race Simulator");

        this.setLayout(new BorderLayout());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);



        display = new JTextArea(20, 50);
        display.setBackground(new Color(40, 44, 52));
        display.setForeground(Color.WHITE);
        display.setCaretColor(Color.WHITE);
        display.setFont(new Font("Monospaced", Font.PLAIN, 18));

        JPanel centerPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("TYPING RACE SIMULATOR", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBackground(new Color(40, 44, 52));
        title.setOpaque(true);
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        centerPanel.add(title, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(display), BorderLayout.CENTER);
        this.add(centerPanel, BorderLayout.CENTER);

        JPanel raceSettings = buildRaceSettingsPanel();
        playerFormPanel = new JPanel();
        playerFormPanel.setLayout(new BoxLayout(playerFormPanel, BoxLayout.Y_AXIS));

        JScrollPane rightScroll = new JScrollPane(playerFormPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rightScroll.setPreferredSize(new Dimension(180, 500));

        this.add(raceSettings, BorderLayout.WEST);

        this.add(rightScroll, BorderLayout.EAST);
        this.pack();
        this.setVisible(true);
    }

    // LEFT PANEL. Player Count + Race Length and modifiers
    private JPanel buildRaceSettingsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new Dimension(200, 500));

        panel.add(new JLabel("Difficulty"));
        difficultyBox = new JComboBox<>(new String[]{"Short", "Medium", "Long"});
        difficultyBox.setMaximumSize(new Dimension(160, 28));
        panel.add(difficultyBox);
        difficultyBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(new JLabel("Players"));
        playerCountSpinner = new JSpinner(new SpinnerNumberModel(2, 2, 6, 1));
        playerCountSpinner.setMaximumSize(new Dimension(160, 28));
        panel.add(playerCountSpinner);
        playerCountSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(Box.createVerticalStrut(10));
        startBtn = new JButton("Start Race");
        startBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(startBtn);

        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Modifiers"));

        autocorrectCB = new JCheckBox("Autocorrect");
        caffeineCB    = new JCheckBox("Caffeine Mode");
        nightShiftCB  = new JCheckBox("Night Shift");

        panel.add(autocorrectCB);
        panel.add(caffeineCB);
        panel.add(nightShiftCB);

        autocorrectCB.setMaximumSize(new Dimension(200, 28));
        caffeineCB.setMaximumSize(new Dimension(200, 28));
        nightShiftCB.setMaximumSize(new Dimension(200, 28));

        autocorrectCB.setAlignmentX(Component.LEFT_ALIGNMENT);
        caffeineCB.setAlignmentX(Component.LEFT_ALIGNMENT);
        nightShiftCB.setAlignmentX(Component.LEFT_ALIGNMENT);

        restartBtn = new JButton("Full Restart");
        restartBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        restartBtn.setMaximumSize(new Dimension(200, 28));
        panel.add(restartBtn);

        panel.add(Box.createVerticalStrut(10));

        quickRestartBtn = new JButton("Race Restart");
        quickRestartBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickRestartBtn.setMaximumSize(new Dimension(200, 28));
        panel.add(quickRestartBtn);


        return panel;
    }

    // RIGHT PANEL (creates new comboboxes for each new player in rebuildPLayerForms())
    public static class PlayerForm extends JPanel {

        private final JTextField nameField;
        private final JSpinner accuracySpinner;
        private final JComboBox<String> styleBox;
        private final JComboBox<String> keyboardBox;
        private final JComboBox<String> symbolBox;
        private final JComboBox<String> attachmentBox;

        private static JLabel formLabel(String text) {
            JLabel l = new JLabel(text);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            return l;
        }

        public PlayerForm(int number) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(8, 0, 8, 0));

            add(formLabel("-- Player " + number + " --"));

            add(formLabel("Name"));
            nameField = new JTextField("Player " + number);
            nameField.setMaximumSize(new Dimension(160, 28));
            nameField.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(nameField);

            add(formLabel("Accuracy"));
            accuracySpinner = new JSpinner(new SpinnerNumberModel(0.85, 0.0, 1.0, 0.01));
            accuracySpinner.setAlignmentX(Component.CENTER_ALIGNMENT);
            accuracySpinner.setMaximumSize(new Dimension(160, 28));
            add(accuracySpinner);

            add(formLabel("Typing Style"));
            styleBox = new JComboBox<>(new String[]{
                    "Touch Typist", "Hunt & Peck", "Phone Thumbs", "Voice to Text", "Default"});
            styleBox.setAlignmentX(Component.CENTER_ALIGNMENT);
            styleBox.setMaximumSize(new Dimension(160, 28));
            add(styleBox);

            add(formLabel("Keyboard"));
            keyboardBox = new JComboBox<>(new String[]{
                    "Mechanical", "Membrane", "Touchscreen", "Stenography", "Default"});
            add(keyboardBox);

            add(formLabel("Symbol"));
            symbolBox = new JComboBox<>(new String[]{
                    "Default", "🐺 Wolf", "🐱 Cat", "🐯 Tiger", "🐴 Horse", "🦁 Lion", "🐵 Monkey"});
            add(symbolBox);

            add(formLabel("Attachment"));
            attachmentBox = new JComboBox<>(new String[]{
                    "A. Wrist Support", "B. Energy Drink", "C. Headphones"});
            add(attachmentBox);
        }

        public String getPlayerName()     { return nameField.getText().trim(); }
        public double getAccuracy()       { return ((Number) accuracySpinner.getValue()).doubleValue(); }
        public int    getTypingStyle()    { return styleBox.getSelectedIndex() + 1; }
        public int    getKeyboardType()   { return keyboardBox.getSelectedIndex() + 1; }
        public String getAttachmentCode() { return new String[]{"A","B","C"}[attachmentBox.getSelectedIndex()]; }
        public String getSymbolChoice() {
            int i = symbolBox.getSelectedIndex();
            if (i == 0) return "NONE";
            return new String[]{"WOLF","CAT","TIGER","HORSE","LION","MONKEY"}[i - 1];
        }
    }

    public void rebuildPlayerForms(int count) {
        playerForms.clear();
        playerFormPanel.removeAll();
        for (int i = 0; i < count; i++) {
            PlayerForm pf = new PlayerForm(i + 1);
            playerForms.add(pf);
            playerFormPanel.add(pf);
        }
        playerFormPanel.revalidate();
        playerFormPanel.repaint();
    }

    public ArrayList<PlayerForm> getPlayerForms() { return playerForms; }


    public void updateDisplay(String text) {
        display.setText(text);
    }

    public JButton getStartButton() { return startBtn; }
}