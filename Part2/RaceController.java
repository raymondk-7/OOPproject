import javax.swing.Timer;
import java.awt.event.ActionEvent;

public class RaceController {

    private int turnCounter = 0;
    private TypingRace model;
    private RaceWindow view;
    private Timer timer;

    public RaceController(TypingRace m, RaceWindow v) {
        this.model = m;
        this.view = v;

        view.getStartButton().addActionListener(e -> startTimer());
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
                
                view.updateDisplay(model.getRaceStateString() + "\n\n [!] RACE OVER. Check console to restart or exit.");

                model.finishRace();
            }
        });
        timer.start();
    }
}