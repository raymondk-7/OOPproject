import java.util.concurrent.TimeUnit;
import java.lang.Math;
import java.util.*;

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
    public TypingRace(int passageLength)
    {
        this.passageLength = passageLength;

    }

    /**
     * Seats a typist at the given seat number (1, 2, or 3).
     *
     * @param count the number of competitors
     *
     */
    public void addTypist(int count)
    {
        //For each restart.
        racers.clear();

        String userInput;


        String playerName;
        double accuracy = -1.0;

        String[] symbols = {"①", "②", "③", "④", "⑤", "⑥"};

        HashMap<String, String> animalSymbols = new HashMap<>();
        animalSymbols.put("WOLF", "🐺");
        animalSymbols.put("CAT", "🐱");
        animalSymbols.put("TIGER", "🐯");
        animalSymbols.put("HORSE", "🐴");
        animalSymbols.put("LION", "🦁");
        animalSymbols.put("MONKEY", "🐵");

        for (int i = 0; i < count; i++) {

            accuracy = -1.0;

            System.out.println("--- PLAYER " + (i + 1) + " ---");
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




            Typist newTypist = new Typist(symbols[i], playerName, accuracy);

            newTypist.setTypingStyle(TypingStyleSelect()); //calls method to determine parameter for typing style
            newTypist.setKeyboardType(KeyboardTypeSelect()); //calls method to determine parameter for typing style
            newTypist.setSymbol(symbolSelect(animalSymbols)); //In case the user wants a special symbol




            racers.add(newTypist);
        }
    }

    /**
     * Starts the typing race.
     * All typists are reset to the beginning, then the simulation runs
     * turn by turn until one typist completes the full passage.
     * Note from Ty: "I didn't bother printing the winner at the end,
     * you can probably figure that out yourself."
     */
    public void startRace() {
        int raceTurns = 0;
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


        while (!finished) {
            raceTurns++;

            if (raceTurns == 11 && caffeineMode) {

                System.out.println();
                System.out.println("--- CAFFEINE MODE ---");
                System.out.println("--- Accuracy increased! ---");
                System.out.println("--- Burnout duration decreased! ---");
                System.out.println();

                BURNOUT_DURATION = 1;

                for (Typist t : racers) {


                    double currentAccuracy = t.getAccuracy();
                    if (currentAccuracy - 0.2 > 1) {
                        currentAccuracy = 1; // Soft cap
                    } else {
                        double newAccuracy = Math.round((currentAccuracy + 0.20) * 100.0) / 100.0;
                        // ^ rounds to 2dp
                        t.setAccuracy(newAccuracy);
                    }
                }
                // the PDF was kind of unclear about whether wpm increases or just accuracy.
                // 11 instead of 10 since if statement is AT THE TOP. change is made after 10 turns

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
                    break; // Stops checking others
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

        for (Typist t : racers) {
            if (raceFinishedBy(t)) {
                System.out.println("*** THE WINNER IS: " + t.getName() + "! ***");
                break; // Once we find the winner, we don't need to check the others
            }
        }

        printProgressLeaderboard(); // Also awards points
        printPointsLeaderboard();
        statsAndAnalytics();

        restartRace();


    }

    public void restartRace() {

        String userInput;

        do {

            System.out.print("\n Would you like to start a new race? (YES/NO)");
            userInput = sc.nextLine().toUpperCase(); // Make it uppercase to match conditions

        } while (!"YES".equals(userInput) && !"NO".equals(userInput));

        if ("YES".equals(userInput)) {

            System.out.println("You may change the race's length and its modifiers.");

            TypingRace race = new TypingRace(0);

            race.passageLength = race.selectPassage();
            race.addModifiers();
            race.startRace();

        }
    }

    public void printProgressLeaderboard() {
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

            // 4. Update the typist's cumulative total
            t.addPoints(pointsToGive);

        }

        // Print results
        System.out.println("\n--- CURRENT RANKINGS ---");
        for (int i = 0; i < leaderboard.size(); i++) {
            Typist t = leaderboard.get(i);
            System.out.printf("%d. %-10s (%d/%d chars)%n", (i + 1), t.getName(), t.getProgress(), passageLength);
        }
        System.out.println("------------------------\n");
    }

    public void printPointsLeaderboard() {

        ArrayList<Typist> pointsLeaderboard = new ArrayList<>(racers);
        pointsLeaderboard.sort((a, b) -> Integer.compare(b.getPoints(), a.getPoints()));

        System.out.println("\n--- POINTS LEADERBOARD ---");
        for (int i = 0; i < pointsLeaderboard.size(); i++) {
            Typist t = pointsLeaderboard.get(i);
            System.out.printf("%d. %-10s (%d points)\n", (i + 1), t.getName(), t.getPoints());
        }
        System.out.println("------------------------\n");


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

        double effectiveAccuracy = theTypist.getAccuracy();

        if ("B".equals(theTypist.getAttachment())) {
            if (theTypist.getProgress() < passageLength / 2) {
                effectiveAccuracy += 0.10; // Boost in first half
                System.out.println("\nENERGY DRINK! Accuracy boosted by 10%\n");
            } else {
                effectiveAccuracy -= 0.10; // Penalty in second half
                System.out.println("\n! ENERGY DRINK ! Accuracy reduced by 10%!\n");
            }
        }

        // Attempt to type a character
        if (Math.random() < effectiveAccuracy)
        {
            theTypist.typeCharacter();
            theTypist.setCorrectKey();
        }

        // Mistype check — the probability should reflect the typist's accuracy
        if (Math.random() < (1.0 - effectiveAccuracy) * MISTYPE_BASE_CHANCE)
        {
            theTypist.slideBack(SLIDE_BACK_AMOUNT);
            theTypist.setMistypeKey();
        }

        // Burnout check — pushing too hard increases burnout risk
        // (probability scales with accuracy squared, capped at ~0.05)
        if (Math.random() < 0.05 * effectiveAccuracy * effectiveAccuracy)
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

        for (Typist t : racers) {
            printSeat(t, turns);
            System.out.println();
        }

        multiplePrint('=', passageLength + 3);
        System.out.println();
        System.out.println("  [~] = burnt out    [<] = just mistyped");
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
        theTypist.setWordsPerMinute(wpm);
        if (wpm > theTypist.getBestWPM()) {
            theTypist.setBestWPM(wpm);
        }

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
            case "Short" -> {
                raceType = "Short";
                return 50;
            }
            case "Medium" -> {
                raceType = "Medium";
                return 100;
            }
            case "Long" -> {
                raceType = "Long";
                return 200; }
            default -> {
                // In case the switch statement is reached and choice = neither given option
                System.out.println("Error encountered, defaulting to Short difficulty.");
                raceType = "Short";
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

        // Actually adds the typists
        addTypist(count);

    }

    // Up to three modifiers allowed: autocorrect, caffeine mode, night shift
    public void addModifiers() {


        System.out.println("-- BEFORE YOU START --");
        System.out.println("There are three modifiers you can configure.");

        boolean autocorrect = toggleModifiers("Autocorrect On/Off: When enabled, the slideBack amount is halved, simulating modern phone keyboards.");
        if (autocorrect) {
            SLIDE_BACK_AMOUNT /= 2;
            System.out.println();
            System.out.println("AUTOCORRECT modifier applied successfully.");
            System.out.println();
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
            System.out.println();
            System.out.println("NIGHT SHIFT modifier applied successfully.");
            System.out.println();
        }
    }

    public boolean toggleModifiers(String message) {

        //Handles boolean values whilst the above method handles the modifier messages.

        String input;

        do {
            System.out.println(message);
            System.out.println("Would you like to toggle this race modifier? (Y/N)");
            input = sc.nextLine().trim().toUpperCase(); // Allows for lowercase
        } while (!input.equals("Y") && !input.equals("N"));

        //Returned to addModifiers
        return input.equals("Y");
    }

    // some switch statements in the next 2 methods.
    public int TypingStyleSelect() {

        int choice = 0;

        do {
            // \n = new line
            System.out.println("\nChoose a typing style:");
            System.out.println("1. Touch Typist\n2. Hunt & Peck\n3. Phone Thumbs\n4. Voice to Text\n5. Default");
            System.out.println("!! EACH OPTION OVERRIDES WRITTEN ACCURACY VALUES !!");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Input not recorded. Please try again.");
                continue;
            }

            if (choice < 1 || choice > 5) {
                System.out.println("Invalid choice. Please try again.");
            }

        } while (choice < 1 || choice > 5); // Keep looping while the choice isn't given

        return choice;
    }

    public int KeyboardTypeSelect() {

        int choice = 0;

        System.out.println();
        System.out.println("--- KEYBOARD TYPE SELECT ---");
        System.out.println();

        do {

            System.out.println("1. Mechanical\n2. Membrane\n3. Touchscreen\n4. Stenography\n5. Default");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Input not recorded. Please try again.");
                continue;
            }

            if (choice < 1 || choice > 5) {
                System.out.println("Invalid choice. Please try again.");
            }

        } while (choice < 1 || choice > 5);

        return choice;
    }

    public String symbolSelect(HashMap<String, String> animalSymbols) {

        String userInput = "";

        System.out.println("\n--- SYMBOL SELECT ---");
        System.out.println("If you would like a different symbol, please select from the choices:");
        System.out.println("(Or type 'NONE' if you wish to keep the default.)\n");

        //Loops through each entry (value = emoji, key = name)
        for (Map.Entry<String, String> entry : animalSymbols.entrySet()) {
            System.out.println(entry.getValue() + " " + entry.getKey());
        }

        while (true) {
            System.out.print("\nYour choice: ");
            userInput = sc.nextLine().toUpperCase(); // Make it uppercase to match keys

            if (userInput.equals("NONE")) {
                return "NONE"; // Keeps the symbol the same
            }

            if (animalSymbols.containsKey(userInput)) {
                return animalSymbols.get(userInput); // Return the emoji associated with the name
            }

            System.out.println("Invalid choice. Please pick a name from the list above.");
        }

    }

    public String attachmentSelect() {

        String userInput;

        System.out.println("\n--- ATTACHMENT SELECT ---");
        System.out.println("CHOOSE ONE of the following attachments for your character:\n ");
        System.out.println("A. Wrist Support: Reduces burnout duration.");
        System.out.println("B. Energy Drink: Increases accuracy for the first half of the race, decreases it in the second half.");
        System.out.println("C. Noise-Cancelling Headphones: Reduces the chance of a mistype.");

        while (true) {
            System.out.print("\nYour choice: ");
            userInput = sc.nextLine().toUpperCase(); // Make it uppercase to match keys

            if (userInput.equals("A") || userInput.equals("B") || userInput.equals("C")) {
                return userInput; // Keeps the symbol the same
            }

            System.out.println("Invalid choice. Please only enter 'A', 'B' or 'C'.");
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


    public static void main(String[] args) {

        // Typing race made
        TypingRace race = new TypingRace(0);

        race.passageLength = race.selectPassage();
        race.seatCount();
        race.addModifiers();

        // Starting the race
        race.startRace();

    }
}
