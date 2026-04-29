/**
 * Write a description of class Typist here.
 * Starter code generously abandoned by Ty Posaurus, your predecessor,
 * who typed with two fingers and considered that "good enough".
 * He left a sticky note: "the slide-back thing is optional probably".
 * It is not optional. Good luck.
 *
 * @author RaymondKabutey
 * @version 1.0
 */
public class Typist {
    // Fields of class Typist
    // Hint: you will need six fields. Think carefully about their types.
    // One of them tracks how far along the passage the typist has reached.
    // Another tracks whether the typist is currently burnt out.
    // A third tracks HOW MANY turns of burnout remain (not just whether they are burnt out).
    // The remaining three should be fairly obvious.

    private final String typistName;
    private String typistSymbol;
    private int progress;
    private boolean burnoutState;
    private int turnsLeft;
    private double typistAccuracy;

    private boolean mistyped;

    // Modifiers
    private int typingStyle;
    private int keyboardType;
    private String typeAttachment;

    // For statistics and analytics:
    private int burnoutCount;
    private int wordsPM;
    private int bestWPM;
    private int correctKey = 0;
    private int mistypeKey = 0;

    // Reward variables

    private int points;


    // Constructor of class Typist

    /**
     * Constructor for objects of class Typist.
     * Creates a new typist with a given symbol, name, and accuracy rating.
     *
     * @param typistSymbol   a single Unicode character representing this typist (e.g. '①', '②', '③')
     * @param typistName     the name of the typist (e.g. "TURBOFINGERS")
     * @param typistAccuracy the typist's accuracy rating, between 0.0 and 1.0
     */
    public Typist(String typistSymbol, String typistName, double typistAccuracy) {
        this.typistSymbol = typistSymbol;
        this.typistName = typistName;
        this.typistAccuracy = typistAccuracy;

        this.progress = 0;
        this.burnoutState = false;
        this.turnsLeft = 0;
        this.burnoutCount = 0;

        this.mistyped = false;
        this.points = 0;
    }


    // Methods of class Typist

    /**
     * Sets this typist into a burnout state for a given number of turns.
     * A burnt-out typist cannot type until their burnout has worn off.
     *
     * @param turns the number of turns the burnout will last
     */
    public void burnOut(int turns) {

        this.burnoutState = true;

        System.out.println("! BURNOUT !\n");

        burnoutCount++;

        switch (this.typingStyle) {
            case 1: // Touch Typist (for more proficient typists)
                this.turnsLeft = turns - 1;
                System.out.println("TOUCH TYPIST: -1 Burnout Turn.");
                break;
            case 2: // Hunt & Peck (untraditional habit)
                this.turnsLeft = turns + 1;
                System.out.println("HUNT AND PECK: +1 Burnout Turn.");
                break;
            case 3: // Phone Thumbs
                this.turnsLeft = turns + 1;
                System.out.println("PHONE THUMBS: +1 Burnout Turn.");
                break;
            case 4: // Voice-to-Text (in case of inaccuracy)
                this.turnsLeft = turns + 2;
                System.out.println("VOICE-TO-TEXT: +2 Burnout Turns.");
                break;
            default: // All other options
                this.turnsLeft = turns;
                break;
        }

        if ("A".equals(typeAttachment)) {
            turns -= 1;
            System.out.println("WRIST SUPPORT! -1 Burnout Turn.");
        }

        System.out.println("\nBurning out will last " + turns + " turns.");
    }

    /**
     * Reduces the remaining burnout counter by one turn.
     * When the counter reaches zero, the typist recovers automatically.
     * Has no effect if the typist is not currently burnt out.
     */
    public void recoverFromBurnout() {
        if (this.isBurntOut()) {
            this.turnsLeft--;

            if (this.turnsLeft <= 0) {
                this.burnoutState = false;
                this.turnsLeft = 0;
            }
        }
    }

    /**
     * Returns the typist's accuracy rating.
     *
     * @return accuracy as a double between 0.0 and 1.0
     */
    public double getAccuracy() {

        return typistAccuracy;
    }

    public String getTypistName() {
        return typistName;
    }

    /**
     * Returns the typist's current progress through the passage.
     * Progress is measured in characters typed correctly so far.
     * Note: this value can decrease if the typist mistypes.
     *
     * @return progress as a non-negative integer
     */
    public int getProgress() {
        return progress;

    }

    /**
     * Returns the name of the typist.
     *
     * @return the typist's name as a String
     */
    public String getName() {
        return typistName;

    }

    /**
     * Returns the character symbol used to represent this typist.
     *
     * @return the typist's symbol as a char
     */
    public String getSymbol() {
        return typistSymbol;

    }

    /**
     * Returns the number of turns of burnout remaining.
     * Returns 0 if the typist is not currently burnt out.
     *
     * @return burnout turns remaining as a non-negative integer
     */
    public int getBurnoutTurnsRemaining() {
        return turnsLeft;
    }

    /**
     * Resets the typist to their initial state, ready for a new race.
     * Progress returns to zero, burnout is cleared entirely.
     */
    public void resetToStart() {
        progress = 0;
        burnoutState = false;
        turnsLeft = 0;
    }

    /**
     * Returns true if this typist is currently burnt out, false otherwise.
     *
     * @return true if burnt out
     */
    public boolean isBurntOut() {
        return burnoutState;
    }

    /**
     * Advances the typist forward by one character along the passage.
     * Should only be called when the typist is not burnt out.
     */
    public void typeCharacter() {
        this.progress++;
    }

    /**
     * Moves the typist backwards by a given number of characters (a mistype).
     * Progress cannot go below zero — the typist cannot slide off the start.
     *
     * @param amount the number of characters to slide back (must be positive)
     */
    public void slideBack(int amount) {
        this.progress -= amount;

        if (this.progress < 0) {
            this.progress = 0;
        }

        this.mistyped = true; // Mistype flag assigned
    }

    /**
     * Sets the accuracy rating of the typist.
     * Values below 0.0 should be set to 0.0; values above 1.0 should be set to 1.0.
     *
     * @param newAccuracy the new accuracy rating
     */
    public void setAccuracy(double newAccuracy) {
        // typistAccuracy is either corrected to 0.0 from a negative number or 1.0 from a larger value.
        this.typistAccuracy = Math.max(0.0, Math.min(1.0, newAccuracy));
    }

    /**
     * Sets the symbol used to represent this typist.
     *
     * @param newSymbol the new symbol character
     */
    public void setSymbol(String newSymbol) {
        if (!"NONE".equals(newSymbol)) {
            this.typistSymbol = newSymbol;
        }
    }

    public boolean hasMistyped() {
        return mistyped;
    }

    public void setMistype(boolean status) {
        this.mistyped = status;
    }

    // change burnout duration for each?
    public void setTypingStyle(int tsChoice) {
        this.typingStyle = tsChoice;

        switch (tsChoice) {
            case 1: // Touch Typist
                System.out.println("Touch Typist style selected. (-1 Burnout Turn)");
                this.typistAccuracy = 0.90;
                break;

            case 2: // Hunt & Peck
                System.out.println("Hunt & Peck style selected. (+1 Burnout Turn)");
                this.typistAccuracy = 0.70;
                break;

            case 3: // Phone Thumbs
                System.out.println("Phone Thumbs style selected. (+1 Burnout Turn)");
                this.typistAccuracy = 0.60;
                break;

            case 4: // Voice-to-Text
                System.out.println("Voice-To-Text style selected. (+3 Burnout Turns)");
                this.typistAccuracy = 0.85;
                break;

            default:
                // This is a safety net in case a weird number gets through
                System.out.println("Default style selected.");
                break;

        }

    }

    public void setKeyboardType(int kbChoice) {
        switch (kbChoice) {
            case 1: // Mechanical
                System.out.println("Mechanical Type selected. (-5% Mistype Chance)");
                break;

            case 2: // Membrane
                System.out.println("Membrane Type selected. (+10% Mistype Chance)");
                break;

            case 3: // Touchscreen
                System.out.println("Touchscreen Type selected. (+20% Mistype Chance)");
                break;

            case 4: // Stenography
                System.out.println("Stenography type selected. (-15% Mistype Chance)");
                break;

            default:
                // This is a safety net in case a weird number gets through
                System.out.println("Default keyboard type selected.");
                break;

        }
    }

    public int getKeyboardType() {
        return keyboardType;
    }

    public void setTypeAttachment(String choice) {
        switch (choice) {
            case "A": // Wrist Support
                this.typeAttachment = choice;
                System.out.println("Wrist support attachment selected. (-1 Burnout Turn)");
                break;

            case "B": // Energy Drink
                this.typeAttachment = choice;
                System.out.println("Energy drink attachment selected. (Rebalanced accuracy!)");
                break;

            case "C": // Headphones
                this.typeAttachment = choice;
                System.out.println("Non-cancelling headphones selected. (-5% Mistype Chance)");
                break;

            default:
                // This case won't ever be reached.
                System.out.println("Default setup selected.");
                break;

        }
    }

    public String getAttachment() {
        return typeAttachment;
    }

    // Stats and analytics

    public void setWordsPerMinute(int wordsPM) {
        this.wordsPM = wordsPM;
    }

    public int getWordsPerMinute() {
        return wordsPM;
    }

    public int getBurnoutCount() {
        return burnoutCount;
    }

    public void setCorrectKey() {
        this.correctKey++;
    }

    public int getCorrectKey() {
        return correctKey;
    }

    public void setMistypeKey() {
        this.mistypeKey++;
    }

    public int getMistypeKey() {
        return mistypeKey;
    }

    public int getBestWPM() {
        return bestWPM;
    }

    public void setBestWPM(int WPM) {
        this.bestWPM = WPM;
    }

    public void addPoints(int amount) {
        this.points += amount;
    }

    public int getPoints() {
        return points;
    }


}