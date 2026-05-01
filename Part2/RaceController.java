import javax.swing.*;
import java.awt.event.*;

public class RaceController {

    private int turnCounter = 0;
    private final TypingRace model;
    private final RaceWindow view;
    private Timer timer;

    public RaceController(TypingRace m, RaceWindow v) {
        this.model = m;
        this.view = v;

        view.rebuildPlayerForms(2);

        view.playerCountSpinner.addChangeListener(e -> view.rebuildPlayerForms(view.getPlayerCount()));

        view.getStartButton().addActionListener(e -> onStart());

        view.getRestartButton().addActionListener(e -> onRestart());

        view.getQuickRestartBtn().addActionListener(e -> onQuickRestart());

    }

    private void startTimer() {

        this.turnCounter = 0;

        timer = new Timer(200, e -> {
            if (!model.isFinished()) {
                turnCounter++;
                model.runOneTurn(turnCounter);
                view.updateDisplay(model.getRaceStateString());
            } else {
                timer.stop();

                view.updateDisplay(
                        model.getRaceStateString() + "\n\n!! RACE OVER !!\n" +
                                model.printProgressLeaderboard() +
                                model.printPointsLeaderboard()
                );

                model.statsAndAnalytics();
                view.getRestartButton().setEnabled(true);
                view.getQuickRestartBtn().setEnabled(true);
            }
        });
        timer.start();
    }

    private void onStart() {

        //Prevents a quick restart bug where points would be gained infinitely
        view.getStartButton().setEnabled(false);
        view.getRestartButton().setEnabled(false);
        view.getQuickRestartBtn().setEnabled(false);
        view.setPlayerFormsEnabled(false);
        view.playerCountSpinner.setEnabled(false);
        // read difficulty
        int passageLen;
        switch (view.getDifficultyBox().getSelectedIndex()) {
            case 0  -> passageLen = 50;
            case 1  -> passageLen = 100;
            default -> passageLen = 200;
        }
        model.setPassageLength(passageLen);

        String[] animalKeys   = {"WOLF","CAT","TIGER","HORSE","LION","MONKEY"};
        String[] animalEmojis = {"🐺","🐱","🐯","🐴","🦁","🐵"};
        String[] defSymbols   = {"①","②","③","④","⑤","⑥"};

        // build typists from forms added by RaceWindow()
        model.clearRacers();
        for (int i = 0; i < view.getPlayerForms().size(); i++) {
            RaceWindow.PlayerForm pf = view.getPlayerForms().get(i);
            String name = pf.getPlayerName();
            double acc  = pf.getAccuracy();

            String symbol = defSymbols[i];
            String choice = pf.getSymbolChoice();
            if (!"NONE".equals(choice)) {
                for (int k = 0; k < animalKeys.length; k++) {
                    if (animalKeys[k].equals(choice)) { symbol = animalEmojis[k]; break; }
                }
            }

            Typist t = new Typist(symbol, name, acc);
            t.setTypingStyle(pf.getTypingStyle());
            t.setKeyboardType(pf.getKeyboardType());
            t.setTypeAttachment(pf.getAttachmentCode());
            model.addBuiltTypist(t);
        }

        model.startRace();
        startTimer();
    }

    private void onRestart() {
        int choice = JOptionPane.showConfirmDialog(
                null,
                "Are you sure? This will clear all player settings!",
                "Restart",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            if (timer != null) timer.stop();
            turnCounter = 0;
            model.resetModifiers();
            model.clearRacers();
            view.updateDisplay("");
            view.getStartButton().setEnabled(true);
            view.setPlayerFormsEnabled(true);
        }
    }

    private void onQuickRestart() {

        int choice = JOptionPane.showConfirmDialog(
                null,
                "Are you ready? This will start a new race.",
                "Quick Restart",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            if (model.getRacers().isEmpty()) {
                JOptionPane.showMessageDialog(null, "No players in the race yet!");
                return;
            } else {
                if (timer != null) timer.stop();
                turnCounter = 0;
                model.resetModifiers();
                view.updateDisplay("");
                model.resetRacers();
                model.startRace();
                startTimer();
            }
        }
    }


}