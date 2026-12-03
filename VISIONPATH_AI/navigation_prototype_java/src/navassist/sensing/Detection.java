package navassist.sensing;

/** One object reported by a detector, relative to the user. */
public class Detection {
    public enum Side { AHEAD, LEFT, RIGHT }

    public final String label;
    public final int distance;   // in steps
    public final Side side;
    public final double risk;    // higher = more dangerous

    public Detection(String label, int distance, Side side, double risk) {
        this.label = label;
        this.distance = distance;
        this.side = side;
        this.risk = risk;
    }
}
