package navassist.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Simple occupancy-grid world: static cells plus moving obstacles. */
public class GridMap {
    private final int width;
    private final int height;
    private final Cell[][] cells;
    private final List<MovingObstacle> movers = new ArrayList<>();
    private Point start = new Point(1, 1);
    private Point goal = new Point(1, 1);

    private GridMap(int w, int h) {
        this.width = w;
        this.height = h;
        this.cells = new Cell[h][w];
    }

    /**
     * Legend: # wall, P pole, V vehicle, H stairs, o pedestrian,
     * S start, D default destination, . free.
     */
    public static GridMap parse(String[] rows) {
        GridMap m = new GridMap(rows[0].length(), rows.length);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char c = rows[y].charAt(x);
                Cell cell = Cell.FREE;
                switch (c) {
                    case '#': cell = Cell.WALL; break;
                    case 'P': cell = Cell.POLE; break;
                    case 'V': cell = Cell.VEHICLE; break;
                    case 'H': cell = Cell.STAIRS; break;
                    case 'o': m.movers.add(new MovingObstacle(new Point(x, y), "person")); break;
                    case 'S': m.start = new Point(x, y); break;
                    case 'D': m.goal = new Point(x, y); break;
                    default: break;
                }
                m.cells[y][x] = cell;
            }
        }
        return m;
    }

    public int width() { return width; }
    public int height() { return height; }
    public Point start() { return start; }
    public Point goal() { return goal; }
    public List<MovingObstacle> movers() { return movers; }

    public boolean inBounds(Point p) { return p.x >= 0 && p.y >= 0 && p.x < width && p.y < height; }
    public Cell cellAt(Point p) { return inBounds(p) ? cells[p.y][p.x] : Cell.WALL; }

    public MovingObstacle moverAt(Point p) {
        for (MovingObstacle m : movers) if (m.pos.equals(p)) return m;
        return null;
    }

    public boolean isBlocked(Point p) {
        return cellAt(p) != Cell.FREE || moverAt(p) != null;
    }

    /** Label of whatever occupies the cell, or null if it is free. */
    public String labelAt(Point p) {
        MovingObstacle m = moverAt(p);
        if (m != null) return m.label;
        return cellAt(p).label;
    }

    /** Advance all pedestrians by (at most) one random step. */
    public void tickMovers(Point user, Random rnd) {
        Heading[] dirs = Heading.values();
        for (MovingObstacle m : movers) {
            if (rnd.nextDouble() > 0.6) continue;
            Point c = m.pos.step(dirs[rnd.nextInt(4)], 1);
            if (inBounds(c) && cellAt(c) == Cell.FREE && moverAt(c) == null && !c.equals(user)) {
                m.pos = c;
            }
        }
    }
}
