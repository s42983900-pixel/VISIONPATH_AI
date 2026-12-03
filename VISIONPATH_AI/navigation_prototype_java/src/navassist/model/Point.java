package navassist.model;

/** Immutable grid coordinate. x grows to the east, y grows to the south. */
public final class Point {
    public final int x;
    public final int y;

    public Point(int x, int y) { this.x = x; this.y = y; }

    public Point step(Heading h, int n) { return new Point(x + h.dx * n, y + h.dy * n); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point)) return false;
        Point p = (Point) o;
        return x == p.x && y == p.y;
    }
    @Override public int hashCode() { return 31 * x + y; }
    @Override public String toString() { return "(" + x + "," + y + ")"; }
}
