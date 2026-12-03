package navassist.model;

/** A dynamic obstacle (e.g. a pedestrian) that wanders randomly. */
public class MovingObstacle {
    public Point pos;
    public final String label;

    public MovingObstacle(Point pos, String label) { this.pos = pos; this.label = label; }
}
