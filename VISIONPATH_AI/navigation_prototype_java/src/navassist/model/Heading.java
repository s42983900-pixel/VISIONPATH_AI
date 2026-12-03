package navassist.model;

/** The direction the user is currently facing. */
public enum Heading {
    NORTH(0, -1), EAST(1, 0), SOUTH(0, 1), WEST(-1, 0);

    public final int dx;
    public final int dy;

    Heading(int dx, int dy) { this.dx = dx; this.dy = dy; }

    public Heading right() { return values()[(ordinal() + 1) % 4]; }
    public Heading left() { return values()[(ordinal() + 3) % 4]; }

    /** Heading needed to move from a to the adjacent cell b (null if not adjacent). */
    public static Heading between(Point a, Point b) {
        for (Heading h : values()) {
            if (a.x + h.dx == b.x && a.y + h.dy == b.y) return h;
        }
        return null;
    }
}
