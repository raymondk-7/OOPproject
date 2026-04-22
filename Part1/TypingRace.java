import java.util.concurrent.TimeUnit;
import java.lang.Math;
import java.util.Scanner;
import java.util.ArrayList;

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

    Scanner sc = new Scanner(System.in);
    private ArrayList<Typist> racers = new ArrayList<>();

    private int passageLength;   // Total characters in the passage to type


    // Accuracy thresholds for mistype and burnout events
    // (Ty tuned these values "by feel". They may need adjustment.)
    private static final double MISTYPE_BASE_CHANCE = 0.2;
    private static int SLIDE_BACK_AMOUNT   = 2;
    private static final int    BURNOUT_DURATION     = 3;
    private boolean caffeineMode = false;

    /**
     * Constructor for objects of class TypingRace.
     * Sets up the race with a passage of the given length.
     * Initially there are no typists seated.
     *
     * @param passageLength the number of characters in the passage to type
     */
    public TypingRace(int passageLength)
    {
        this.passageLength = passageLength;

    }

    /**
     * Seats a typist at the given seat number (1, 2, or 3).
     *
     * @param theTypist  the typist to seat
     * @param seatNumber the seat to place them in (1–3)
     */
    public void addTypist(Typist theTypist, int seatNumber)
    {
        if (seatNumber == 1)
        {
            seat1Typist = theTypist;
        }
        else if (seatNumber == 2)
        {
            seat2Typist = theTypist;
        }
        else if (seatNumber == 3)
        {
            seat3Typist = theTypist;
        }
        else
        {
            System.out.println("Cannot seat typist at seat " + seatNumber + " — there is no such seat.");
        }
    }

    /**
     * Starts the typing race.
     * All typists are reset to the beginning, then the simulation runs
     * turn by turn until one typist completes the full passage.
     * Note from Ty: "I didn't bother printing the winner at the end,
     * you can probably figure that out yourself."
     */
    public void startRace()
    {
        int raceTurns = 0;
        boolean finished = false;



        // Reset all typists to the start of the passage
        // (Ty was in a hurry here)
        seat1Typist.resetToStart();
        seat2Typist.resetToStart();
        seat3Typist.resetToStart();


        while (!finished)
        {
            raceTurns++;

                if (raceTurns == 11) {

                    for (Typist t : racers) {

                        double currentAccuracy = t.getAccuracy();
                        if (currentAccuracy - 0.2 > 1) {
                            currentAccuracy = 1; // Soft cap
                        } else {
                            t.setAccuracy(currentAccuracy + 0.2);
                        }
                    }
                    // the PDF was kind of unclear about whether wpm increases or just accuracy.
                    // 11 instead of 10 since if statement is AT THE TOP. change is made after 10 turns

                }
            }

            // Advance each typist by one turn
            for (Typist t : racers) {
                advanceTypist(t);
            }

            // Print the current state of the race
            printRace(raceTurns);

            // Check if any typist has finished the passage
            for (Typist t : racers) {
                if (raceFinishedBy(t)) {
                    finished = true;
                    break; // Stop checking others! We found a winner.
                }
            }

            // Wait 200ms between turns so the animation is visible
            try {
                TimeUnit.MILLISECONDS.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // TODO (Task 2a): Print the winner's name here (DONE)

        System.out.println("★★★ RACE FINISHED !!! ★★★");
        if (raceFinishedBy(seat1Typist)) {
            System.out.println("★★★ THE WINNER IS: " + seat1Typist.getName() + "! ★★★");
        } else if (raceFinishedBy(seat2Typist)) {
            System.out.println("★★★ THE WINNER IS: " + seat2Typist.getName() + "! ★★★");
        } else {
            System.out.println("★★★ THE WINNER IS: " + seat3Typist.getName() + "! ★★★");
        }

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
     * @param theTypist the typist to advance
     */
    private void advanceTypist(Typist theTypist)
    {
        theTypist.setMistype(false);

        if (theTypist.isBurntOut())
        {
            // Recovering from burnout — skip this turn
            theTypist.recoverFromBurnout();
            return;
        }

        // Attempt to type a character
        if (Math.random() < theTypist.getAccuracy())
        {
            theTypist.typeCharacter();
        }

        // Mistype check — the probability should reflect the typist's accuracy
        if (Math.random() < (1.0 - theTypist.getAccuracy()) * MISTYPE_BASE_CHANCE)
        {
            theTypist.slideBack(SLIDE_BACK_AMOUNT);
        }

        // Burnout check — pushing too hard increases burnout risk
        // (probability scales with accuracy squared, capped at ~0.05)
        if (Math.random() < 0.05 * theTypist.getAccuracy() * theTypist.getAccuracy())
        {
            theTypist.burnOut(BURNOUT_DURATION);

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
     * Prints the current state of the race to the terminal.
     * Shows each typist's position along the passage, burnout state,
     * and a WPM estimate based on current progress.
     */
    private void printRace(int turns)
    {
        System.out.print('\u000C'); // Clear terminal

        System.out.println("  TYPING RACE — passage length: " + passageLength + " chars");
        multiplePrint('=', passageLength + 3);
        System.out.println();

        printSeat(seat1Typist, turns);
        System.out.println();

        printSeat(seat2Typist, turns);
        System.out.println();

        printSeat(seat3Typist, turns);
        System.out.println();

        multiplePrint('=', passageLength + 3);
        System.out.println();
        System.out.println("  [zz] = burnt out    [<] = just mistyped");
    }

    /**
     * Prints a single typist's lane.

     * Examples:
     *   |          ⌨           | TURBOFINGERS (Accuracy: 0.85)
     *   |    [zz]              | HUNT_N_PECK  (Accuracy: 0.40) BURNT OUT (2 turns)

     * Note: Ty forgot to show when a typist has just mistyped. That would
     * be a nice improvement — perhaps a [<] marker after their symbol.
     *
     * @param theTypist the typist whose lane to print
     */
    private void printSeat(Typist theTypist, int turns)
    {
        int spacesBefore = theTypist.getProgress();
        int spacesAfter  = passageLength - theTypist.getProgress();

        // Calculating WPM for each typist...
        double minutes = (turns * 0.2) / 60.0;
        int wpm = (minutes > 0) ? (int)((theTypist.getProgress() / 5.0) / minutes) : 0;

        System.out.print('|');
        multiplePrint(' ', spacesBefore);

        // Always show the typist's symbol so they can be identified on screen.
        // Append ~ when burnt out so the state is visible without hiding identity.
        System.out.print(theTypist.getSymbol());
        if (theTypist.isBurntOut())
        {
            System.out.print('~');
            spacesAfter--; // symbol + ~ together take two characters
        }
        else if (theTypist.hasMistyped()) {
            System.out.print('<'); // Mistype marker!
            spacesAfter--;
        }

        multiplePrint(' ', spacesAfter);
        System.out.print('|');
        System.out.print(' ');

        // Print name and accuracy
        if (theTypist.isBurntOut()) {
            System.out.print(theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")"
                + " BURNT OUT (" + theTypist.getBurnoutTurnsRemaining() + " turns)");
        }
        else if (theTypist.hasMistyped()) {
            System.out.print(theTypist.getName()
                    + " (Accuracy: " + theTypist.getAccuracy() + ")"
                    + " - HAS MISTYPED!");
        }
        else
        {
            System.out.print(theTypist.getName()
                    + " (Accuracy: " + theTypist.getAccuracy() + ")"
                    + " | " + wpm + " WPM.");
        }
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

    // determine passage length
    public int selectPassage() {

        String choice = "";

        while (!choice.equals("Short") && !choice.equals("Medium") && !choice.equals("Long")) {
            System.out.println("Select Difficulty: (Short = 50 characters, Medium = 100 characters, Long = 200 characters)");
            choice = sc.nextLine();
            if (!choice.equals("Short") && !choice.equals("Medium") && !choice.equals("Long")) {
                System.out.println("Input is case sensitive! Please try again.");
            }
        }

        System.out.println(choice + " difficulty selected successfully.");
        // Switch statement determining what to change the length to
        switch (choice) {
            case "Short" -> { return 50; }
            case "Medium" -> { return 100; }
            case "Long" -> { return 200; }
            default -> {
                // In case the switch statement is reached and choice = neither given option
                System.out.println("Error encountered, defaulting to Short difficulty.");
                return 50;
            }
        }
    }

    // 2-6 players allowed
    public void seatCount() {
        //For each restart.
        racers.clear();

        String userInput;
        int count = 0;

        String playerName;
        double accuracy = -1.0;

        char[] symbols = {'①', '②', '③', '④', '⑤', '⑥'};

        while (count > 6 || count < 2) {

            System.out.println("How many racers will be competing? (2-6)");
            try {
                userInput = sc.nextLine();
                count = Integer.parseInt(userInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please try again");
                count = 0;
            }

        }

        for (int i = 0; i < count; i++) {

            accuracy = -1.0;

            System.out.println("What's the name of this player?");
            playerName = sc.nextLine();

            while (accuracy < 0.0 || accuracy > 1.0) {
                try {
                    System.out.println("What's the accuracy of this player?");
                    userInput = sc.nextLine();
                    accuracy = Double.parseDouble(userInput);
                    accuracy = (double) Math.round(accuracy * 100.0) / 100.0;
                } catch (NumberFormatException e) {
                    System.out.println("Accuracy must be a decimal number up to 1.00.");
                    accuracy = -1.0;
                }
            }

            Typist newTypist = new Typist(symbols[i], playerName, + accuracy);
            racers.add(newTypist);
        }

    }

    // Up to three modifiers allowed: autocorrect, caffeine mode, night shift
    public void addModifiers() {


        System.out.println("-- BEFORE YOU START --");
        System.out.println("There are three modifiers you can configure.");

        boolean autocorrect = toggleModifiers("Autocorrect On/Off: When enabled, the slideBack amount is halved, simulating modern phone keyboards.");
        if (autocorrect) {
            SLIDE_BACK_AMOUNT /= 2;
        }

        boolean caffeine = toggleModifiers("Caffeine Mode: All typists gain a temporary speed boost for the first 10 turns, followed by increased burnout risk.");
        if (caffeine) {
            caffeineMode = true;
        }

        boolean nightShift = toggleModifiers("Night Shift: Accuracy ratings are slightly reduced across the board: everyone is tired.");
        if (nightShift) {
            for (Typist t : racers) {
                // Typist is private. Sets accuracy in typist class
                double currentAccuracy = t.getAccuracy();
                if (currentAccuracy - 0.1 < 0) {
                    currentAccuracy = 0.01; // Soft cap
                } else {
                    t.setAccuracy(currentAccuracy - 0.1);
                }
            }
        }
    }

    public boolean toggleModifiers(String message) {

        //Handles boolean values whilst the above method handles the modifier messages.

        String input;

        do {
            System.out.println(message);
            System.out.println("Would you like to toggle this race modifier? (Y/N");
            input = sc.nextLine().trim().toUpperCase(); // Allows for lowercase
        } while (!input.equals("Y") && !input.equals("N"));

        //Returned to addModifiers
        return input.equals("Y");
    }

    public static void main(String[] args) {

        // Typing race made
        TypingRace race = new TypingRace(0);

        race.passageLength = race.selectPassage();
        race.seatCount();
        race.addModifiers();

        // Adding typists' symbol, name, accuracy and seat number
        race.addTypist(new Typist('①', "Alice", 0.8), 1);
        race.addTypist(new Typist('②', "Bob", 0.7), 2);
        race.addTypist(new Typist('③', "Charlie", 0.6), 3);

        // Starting the race
        race.startRace();
    }
}
