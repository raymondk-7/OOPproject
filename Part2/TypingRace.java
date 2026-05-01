import java.util.concurrent.TimeUnit;
import java.lang.Math;
import java.util.*;
import javax.swing.JOptionPane;

/**
 * A typing race simulation. Three typists race to complete a passage of text,
 * advancing character by character — or sliding backwards when they mistype.
 * Originally written by Ty Posaurus, who left this project to "focus on his
 * two-finger technique". He assured us the code was "basically done".
 * We have found evidence to the contrary.
 *
 * @author TyPosaurus
 * @version 0.7 (the other 0.3 is left as an exercise for the reader)
 */
public class TypingRace {

    private final ArrayList<Typist> racers = new ArrayList<>();

    private int passageLength;   // Total characters in the passage to type


    // Accuracy thresholds for mistype and burnout events
    // (Ty tuned these values "by feel". They may need adjustment.)
    private static double MISTYPE_BASE_CHANCE = 0.3;
    private static int SLIDE_BACK_AMOUNT   = 2;
    private static int   BURNOUT_DURATION     = 4;
    private boolean caffeineMode = false;

    private String raceType;

    /**
     * Constructor for objects of class TypingRace.
     * Sets up the race with a passage of the given length.
     * Initially there are no typists seated.
     *
     * @param passageLength the number of characters in the passage to type
     */
    public TypingRace(int passageLength) {
        this.passageLength = passageLength;
    }

    public void setPassageLength(int passageLength) {
        this.passageLength = passageLength;
    }

    /**
     * Seats a typist at the given seat number (1, 2, or 3).
     *
     *
     */

    public void clearRacers() {
        racers.clear();
    }

    public void addBuiltTypist(Typist t) {
        racers.add(t);
    }

    /**
     * Starts the typing race.
     * All typists are reset to the beginning, then the simulation runs
     * turn by turn until one typist completes the full passage.
     * Note from Ty: "I didn't bother printing the winner at the end,
     * you can probably figure that out yourself."
     */
    public void startRace() {

        boolean finished = false;

        for (Typist t : racers) {
            t.resetToStart();
        }

        System.out.println(raceType + " race has started!");
        System.out.println();

        if (caffeineMode) {
            BURNOUT_DURATION = 1;
        }

        for (Typist t : racers) {
            switch (t.getKeyboardType()) {
                case 1: // Mechanical
                    MISTYPE_BASE_CHANCE -= 0.05;
                    break;

                case 2: // Membrane
                    MISTYPE_BASE_CHANCE += 0.1;
                    break;

                case 3: // Touchscreen
                    MISTYPE_BASE_CHANCE += 0.2;
                    break;

                case 4: // Stenography
                    MISTYPE_BASE_CHANCE -= 0.15;
                    break;

                default:
                    break;

            }

            if ("C".equals(t.getAttachment())) {
                MISTYPE_BASE_CHANCE -= 0.05;
            }
        }


    }

    public String getRaceStateString() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- TYPING RACE ---\n\n");
        for (Typist t : racers) {
            int progress = t.getProgress();
            int barWidth = 40; // fixed display width regardless of passage length
            int filled = (int)((progress / (double) passageLength) * barWidth);

            String status = t.isBurntOut() ? " [~]" : t.hasMistyped() ? " [<]" : "    ";
            sb.append(String.format("%-10s |", t.getName()));
            sb.append("=".repeat(Math.max(0, filled)));
            sb.append(t.getSymbol());
            sb.append(" ".repeat(Math.max(0, barWidth - filled)));
            sb.append("|");
            sb.append(status);
            sb.append(String.format(" %.0f%% acc  %d WPM\n", t.getAccuracy() * 100, t.getWordsPerMinute()));
        }
        sb.append("\n  [~] = burnt out    [<] = just mistyped");

        return sb.toString();
    }

    public boolean isFinished() {
        // Checks if race has finished
        for (Typist t : racers) {
            if (raceFinishedBy(t)) {
                return true; // The Controller will see this and stop the timer
            }
        }
        return false;
    }

    // Advance each typist by one turn
    public void runOneTurn(int turnCount) {

        if (turnCount == 11 && caffeineMode) {
            CaffeineModeActivate(); // Move the accuracy logic here for cleanliness
        }

        for (Typist t : racers) {
            advanceTypist(t);
            double minutes = (turnCount * 0.2) / 60.0;

            // Avoid division by zero at the very start of the race
            int wpm = (minutes > 0) ? (int)((t.getProgress() / 5.0) / minutes) : 0;

            t.setWordsPerMinute(wpm);

            if (wpm > t.getBestWPM()) {
                t.setBestWPM(wpm);
            }
        }
    }

    private void CaffeineModeActivate() {
        System.out.println("\n--- CAFFEINE MODE KICK-IN ---");
        System.out.println("--- Accuracy increased! ---");
        System.out.println("--- Burnout duration decreased! ---\n");
        BURNOUT_DURATION = 1;
        for (Typist t : racers) {
            double currentAccuracy = t.getAccuracy();
            double newAccuracy = Math.min(1.0, Math.round((currentAccuracy + 0.20) * 100.0) / 100.0);
            t.setAccuracy(newAccuracy);
        }
    }

    public String getFinalStats() {
        return "\n*** RACE COMPLETE ***\n (FULL ANALYTICS IN CONSOLE)";
    }


    public void resetModifiers() {
        MISTYPE_BASE_CHANCE = 0.3;
        SLIDE_BACK_AMOUNT  = 2;
        BURNOUT_DURATION  = 4;
        caffeineMode      = false;
    }

    public void resetRacers() {
        for (Typist t : racers) {
            t.resetToStart();
        }
    }

    public ArrayList<Typist> getRacers() {
        return racers;
    }


    public String printProgressLeaderboard() {
        // Makes arrayList of progress
        ArrayList<Typist> leaderboard = new ArrayList<>(racers);

        // Sort in descending order
        leaderboard.sort((a, b) -> Integer.compare(b.getProgress(), a.getProgress()));

        for (int i = 0; i < leaderboard.size(); i++) {
            Typist t = leaderboard.get(i);
            int position = i + 1;
            int pointsToGive = 0;

            // Assign points based on top 3 position
            if (position == 1) {
                pointsToGive = 3; // 1st Place
            }
            else if (position == 2) {
                pointsToGive = 2; // 2nd Place
            }
            else if (position == 3) {
                pointsToGive = 1; // 3rd Place
            }

            t.addPoints(pointsToGive);

        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n--- CURRENT RANKINGS ---\n");
        for (int i = 0; i < leaderboard.size(); i++) {
            Typist t = leaderboard.get(i);
            sb.append(String.format("%d. %-10s (%d/%d chars)%n", (i + 1), t.getName(), t.getProgress(), passageLength));
        }
        sb.append("------------------------ \n");
        return sb.toString();
    }

    public String printPointsLeaderboard() {

        ArrayList<Typist> pointsLeaderboard = new ArrayList<>(racers);
        pointsLeaderboard.sort((a, b) -> Integer.compare(b.getPoints(), a.getPoints()));

        StringBuilder sb = new StringBuilder();
        sb.append("\n--- POINTS LEADERBOARD ---\n");
        for (int i = 0; i < pointsLeaderboard.size(); i++) {
            Typist t = pointsLeaderboard.get(i);
            sb.append(String.format("%d. %-10s (%d points)%n", (i + 1), t.getName(), t.getPoints()));
        }
        sb.append("--------------------------\n");
        return sb.toString();
    }


    /**
     * Simulates one turn for a typist.

     * If the typist is burnt out, they recover one turn's worth and skip typing.
     * Otherwise:
     *   - They may type a character (advancing progress) based on their accuracy.
     *   - They may mistype (sliding back) — the chance of the user mistyping* should decrease
     *     for more accurate typists.
     *   - They may burn out — more likely for very high-accuracy typists
     *     who are pushing themselves too hard.
     *
     * @param t the typist to advance
     */
    private void advanceTypist(Typist t)
    {
        t.setMistype(false);

        if (t.isBurntOut()) {
            t.recoverFromBurnout();
            return;
        }

        double effectiveAccuracy = t.getAccuracy();

        // Energy drink attachment
        if ("B".equals(t.getAttachment())) {
            effectiveAccuracy += (t.getProgress() < passageLength / 2) ? 0.10 : -0.10;
        }

        // Wrist support: shorter burnout
        int effectiveBurnoutDuration = BURNOUT_DURATION;
        if ("A".equals(t.getAttachment())) {
            effectiveBurnoutDuration = Math.max(1, BURNOUT_DURATION - 2);
        }

        // Type a character
        if (Math.random() < effectiveAccuracy) {
            t.typeCharacter();
            t.setCorrectKey();
        }

        // Mistype check
        if (Math.random() < (1.0 - effectiveAccuracy) * MISTYPE_BASE_CHANCE) {
            t.slideBack(SLIDE_BACK_AMOUNT);
            t.setMistypeKey();
        }

        // Burnout check
        if (Math.random() < 0.05 * effectiveAccuracy * effectiveAccuracy) {
            t.burnOut(effectiveBurnoutDuration);
        }
    }

    /**
     * Returns true if the given typist has completed the full passage.
     *
     * @param theTypist the typist to check
     * @return true if their progress has reached or passed the passage length
     */
    private boolean raceFinishedBy(Typist theTypist)
    {
        //Corrected statement
        return theTypist.getProgress() >= passageLength;
    }


    /**
     * Prints a character a given number of times.
     *
     * @param aChar the character to print
     * @param times how many times to print it
     */
    private void multiplePrint(char aChar, int times)
    {
        int i = 0;
        while (i < times)
        {
            System.out.print(aChar);
            i = i + 1;
        }
    }


    public void statsAndAnalytics() {

        for (Typist t : racers) {

            System.out.printf("\n--- PLAYER: %s\n", t.getTypistName());
            System.out.printf("\nRACE WPM: %d", t.getWordsPerMinute());
            System.out.printf("\nPEAK WPM: %d", t.getBestWPM());
            System.out.printf("\nBURNOUT COUNT: %d", t.getBurnoutCount());
            System.out.printf("\nTYPIST ACCURACY PERCENTAGE: %.2f%%\n", ((double) t.getCorrectKey() / (t.getMistypeKey() + t.getCorrectKey()) * 100));

        }

    }


    static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() -> {

            TypingRace race = new TypingRace(0);
            RaceWindow  view = new RaceWindow();
            new RaceController(race, view);

        });
    }
}
