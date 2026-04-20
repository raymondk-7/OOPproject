/**
 * Write a description of class Typist here.
 *
 * Starter code generously abandoned by Ty Posaurus, your predecessor,
 * who typed with two fingers and considered that "good enough".
 * He left a sticky note: "the slide-back thing is optional probably".
 * It is not optional. Good luck.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Typist {
    // Fields of class Typist
    // Hint: you will need six fields. Think carefully about their types.
    // One of them tracks how far along the passage the typist has reached.
    // Another tracks whether the typist is currently burnt out.
    // A third tracks HOW MANY turns of burnout remain (not just whether they are burnt out).
    // The remaining three should be fairly obvious.

    private String typistName;
    private char typistSymbol;
    private int progress;
    private boolean burnoutState;
    private int turnsLeft;
    private double typistAccuracy;

    // Constructor of class Typist

    /**
     * Constructor for objects of class Typist.
     * Creates a new typist with a given symbol, name, and accuracy rating.
     *
     * @param typistSymbol   a single Unicode character representing this typist (e.g. '①', '②', '③')
     * @param typistName     the name of the typist (e.g. "TURBOFINGERS")
     * @param typistAccuracy the typist's accuracy rating, between 0.0 and 1.0
     */
    public Typist(char typistSymbol, String typistName, double typistAccuracy) {
        this.typistSymbol = typistSymbol;
        this.typistName = typistName;
        this.typistAccuracy = typistAccuracy;

        this.progress = 0;
        this.burnoutState = false;
        this.turnsLeft = 0;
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
        this.turnsLeft = turns;

        System.out.println("! BURNOUT !");
        System.out.println("Burning out will last " + turns + " more turns.");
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
    /**
     * Returns the typist's current progress through the passage.
     * Progress is measured in characters typed correctly so far.
     * Note: this value can decrease if the typist mistypes.
     *
     * @return progress as a non-negative integer
     */
    public int getProgress()
    {
        return progress;

    }

    /**
     * Returns the name of the typist.
     *
     * @return the typist's name as a String
     */
    public String getName()
    {
        return typistName;

    }

    /**
     * Returns the character symbol used to represent this typist.
     *
     * @return the typist's symbol as a char
     */
    public char getSymbol()
    {
        return typistSymbol;

    }

    /**
     * Returns the number of turns of burnout remaining.
     * Returns 0 if the typist is not currently burnt out.
     *
     * @return burnout turns remaining as a non-negative integer
     */
    public int getBurnoutTurnsRemaining()
    {
        return turnsLeft;
    }

    /**
     * Resets the typist to their initial state, ready for a new race.
     * Progress returns to zero, burnout is cleared entirely.
     */
    public void resetToStart()
    {
        progress = 0;
        burnoutState = false;
        turnsLeft = 0;
    }

    /**
     * Returns true if this typist is currently burnt out, false otherwise.
     *
     * @return true if burnt out
     */
    public boolean isBurntOut()
    {
        return burnoutState;
    }

    /**
     * Advances the typist forward by one character along the passage.
     * Should only be called when the typist is not burnt out.
     */
    public void typeCharacter()
    {
        this.progress++;
    }

    /**
     * Moves the typist backwards by a given number of characters (a mistype).
     * Progress cannot go below zero — the typist cannot slide off the start.
     *
     * @param amount the number of characters to slide back (must be positive)
     */
    public void slideBack(int amount)
    {
        this.progress -= amount;

        if (this.progress < 0) {
            this.progress = 0;
        }
    }

    /**
     * Sets the accuracy rating of the typist.
     * Values below 0.0 should be set to 0.0; values above 1.0 should be set to 1.0.
     *
     * @param newAccuracy the new accuracy rating
     */
    public void setAccuracy(double newAccuracy)
    {
        // typistAccuracy is either corrected to 0.0 from a negative number or 1.0 from a larger value.
        this.typistAccuracy = Math.max(0.0, Math.min(1.0, newAccuracy));
    }

    /**
     * Sets the symbol used to represent this typist.
     *
     * @param newSymbol the new symbol character
     */
    public void setSymbol(char newSymbol)
    {
        this.typistSymbol = newSymbol;
    }

    public static void main(String[] args) {
        System.out.println("--- TESTING EVIDENCE ---");
        Typist tester = new Typist('T', "Tester", 0.5);


        // That resetToStart() clears both progress and burnout state
        tester.typeCharacter();
        System.out.println(tester.progress);
        tester.burnOut(4);
        tester.recoverFromBurnout();
        tester.recoverFromBurnout();
        System.out.println(tester.burnoutState);
        System.out.println("Turns left: " + tester.turnsLeft);
        tester.resetToStart();
        System.out.println(tester.burnoutState);
        System.out.println("Turns left: " + tester.turnsLeft);
        System.out.println(tester.progress);

    }

}
