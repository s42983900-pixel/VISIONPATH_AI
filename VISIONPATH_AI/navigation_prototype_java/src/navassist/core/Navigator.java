package navassist.core;

import navassist.model.GridMap;
import navassist.model.Heading;
import navassist.model.Point;
import navassist.planner.AStarPlanner;
import navassist.sensing.Detection;
import navassist.sensing.ObjectDetector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * Core navigation loop. Each call to tick() senses the environment, (re)plans if needed,
 * performs one action (turn or step) and returns the spoken guidance for that moment.
 */
public class Navigator {
    private static final double HAZARD_THRESHOLD = 1.5;

    private final GridMap map;
    private final ObjectDetector detector;
    private final AStarPlanner planner = new AStarPlanner();
    private final Random rnd;
    private final LinkedList<Point> path = new LinkedList<>();

    private Point pos;
    private Heading heading = Heading.EAST;
    private Point goal;
    private boolean segmentAnnounced;
    private String lastHazard = "";
    private int stepsWalked;

    public Navigator(GridMap map, ObjectDetector detector, long seed) {
        this.map = map;
        this.detector = detector;
        this.rnd = new Random(seed);
        this.pos = map.start();
    }

    public void setGoal(Point g) {
        this.goal = g;
        path.clear();
        segmentAnnounced = false;
    }

    public Point position() { return pos; }
    public Heading heading() { return heading; }
    public Point goal() { return goal; }
    public int stepsWalked() { return stepsWalked; }
    public List<Point> path() { return Collections.unmodifiableList(path); }
    public boolean arrived() { return goal != null && pos.equals(goal); }
    public GridMap map() { return map; }

    public List<String> tick() {
        List<String> say = new ArrayList<>();
        if (goal == null || arrived()) {
            map.tickMovers(pos, rnd);
            return say;
        }

        // 1. Perception and hazard warning
        String hazard = hazardMessage(detector.detect(map, pos, heading));
        if (hazard != null && !hazard.equals(lastHazard)) say.add(hazard);
        lastHazard = hazard == null ? "" : hazard;

        // 2. Planning / re-planning
        boolean blocked = !path.isEmpty() && map.isBlocked(path.getFirst());
        if (path.isEmpty() || blocked) {
            List<Point> p = planner.plan(map, pos, goal);
            if (p == null) {
                say.add("No safe path available. Please stop and wait.");
                map.tickMovers(pos, rnd);
                return say;
            }
            path.clear();
            path.addAll(p.subList(1, p.size()));
            segmentAnnounced = false;
            say.add(blocked ? "Path blocked. Rerouting." : "Route found. " + path.size() + " steps to destination.");
        }

        // 3. Act: turn first, then walk
        Point next = path.getFirst();
        Heading required = Heading.between(pos, next);
        if (required != heading) {
            if (required == heading.right()) say.add("Turn right");
            else if (required == heading.left()) say.add("Turn left");
            else say.add("Turn around");
            heading = required;
            segmentAnnounced = false;
        } else {
            if (!segmentAnnounced) {
                int n = straightRun();
                say.add("Walk forward " + n + (n == 1 ? " step" : " steps"));
                segmentAnnounced = true;
            }
            pos = path.removeFirst();
            stepsWalked++;
            if (arrived()) say.add("You have arrived at your destination.");
        }

        map.tickMovers(pos, rnd);
        return say;
    }

    /** Number of consecutive path cells in the current heading. */
    private int straightRun() {
        int n = 0;
        Point cur = pos;
        for (Point p : path) {
            if (Heading.between(cur, p) != heading) break;
            n++;
            cur = p;
        }
        return n;
    }

    private String hazardMessage(List<Detection> detections) {
        Detection worst = null;
        for (Detection d : detections) {
            if (d.label.equals("wall") || d.risk < HAZARD_THRESHOLD) continue;
            if (worst == null || d.risk > worst.risk) worst = d;
        }
        if (worst == null) return null;
        String where = worst.side == Detection.Side.AHEAD ? "ahead"
                : worst.side == Detection.Side.LEFT ? "on your left" : "on your right";
        return "Caution, " + worst.label + " " + where + ", " + worst.distance
                + (worst.distance == 1 ? " step" : " steps") + " away";
    }
}
