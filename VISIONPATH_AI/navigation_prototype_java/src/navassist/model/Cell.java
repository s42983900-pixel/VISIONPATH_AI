package navassist.model;

/** Static cell types. Everything except FREE blocks walking. */
public enum Cell {
    FREE(null, 0),
    WALL("wall", 1),
    POLE("pole", 2),
    VEHICLE("vehicle", 3),
    STAIRS("stairs", 4);

    public final String label;
    public final int hazardWeight;

    Cell(String label, int hazardWeight) { this.label = label; this.hazardWeight = hazardWeight; }
}
