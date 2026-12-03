package navassist.planner;

import navassist.model.GridMap;
import navassist.model.Heading;
import navassist.model.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** A* path planner on a 4-connected grid with a small penalty for hugging obstacles. */
public class AStarPlanner {
    private static final double NEAR_OBSTACLE_PENALTY = 0.3;

    private static final class Node {
        final Point p;
        final double g;
        final double f;
        Node(Point p, double g, double f) { this.p = p; this.g = g; this.f = f; }
    }

    /** Returns the path including start and goal, or null if none exists. */
    public List<Point> plan(GridMap map, Point start, Point goal) {
        if (!map.inBounds(goal) || map.isBlocked(goal)) return null;

        PriorityQueue<Node> open = new PriorityQueue<>((a, b) -> Double.compare(a.f, b.f));
        Map<Point, Double> best = new HashMap<>();
        Map<Point, Point> cameFrom = new HashMap<>();
        open.add(new Node(start, 0, heuristic(start, goal)));
        best.put(start, 0.0);

        while (!open.isEmpty()) {
            Node cur = open.poll();
            if (cur.p.equals(goal)) return reconstruct(cameFrom, goal);
            if (cur.g > best.getOrDefault(cur.p, Double.MAX_VALUE)) continue;

            for (Heading h : Heading.values()) {
                Point n = cur.p.step(h, 1);
                if (map.isBlocked(n)) continue;
                double g = cur.g + 1 + NEAR_OBSTACLE_PENALTY * blockedNeighbours(map, n);
                if (g < best.getOrDefault(n, Double.MAX_VALUE)) {
                    best.put(n, g);
                    cameFrom.put(n, cur.p);
                    open.add(new Node(n, g, g + heuristic(n, goal)));
                }
            }
        }
        return null;
    }

    private int blockedNeighbours(GridMap map, Point p) {
        int c = 0;
        for (Heading h : Heading.values()) if (map.isBlocked(p.step(h, 1))) c++;
        return c;
    }

    private double heuristic(Point a, Point b) { return Math.abs(a.x - b.x) + Math.abs(a.y - b.y); }

    private List<Point> reconstruct(Map<Point, Point> cameFrom, Point goal) {
        List<Point> path = new ArrayList<>();
        Point c = goal;
        while (c != null) { path.add(c); c = cameFrom.get(c); }
        Collections.reverse(path);
        return path;
    }
}
