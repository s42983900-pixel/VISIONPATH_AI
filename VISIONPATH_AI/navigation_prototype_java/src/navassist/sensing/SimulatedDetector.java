package navassist.sensing;

import navassist.model.GridMap;
import navassist.model.Heading;
import navassist.model.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulates a forward-looking sensor (camera / ultrasonic) with a short cone of view
 * and scores each object with a risk value = class weight / distance.
 */
public class SimulatedDetector implements ObjectDetector {
    private static final int RANGE = 4;
    private static final Map<String, Integer> WEIGHT = new HashMap<>();
    static {
        WEIGHT.put("wall", 1);
        WEIGHT.put("pole", 2);
        WEIGHT.put("person", 3);
        WEIGHT.put("vehicle", 3);
        WEIGHT.put("stairs", 4);
    }

    @Override
    public List<Detection> detect(GridMap map, Point user, Heading h) {
        List<Detection> out = new ArrayList<>();
        for (int d = 1; d <= RANGE; d++) {
            Point ahead = user.step(h, d);
            add(out, map, ahead, d, Detection.Side.AHEAD);
            if (d <= 2) {
                add(out, map, ahead.step(h.left(), 1), d, Detection.Side.LEFT);
                add(out, map, ahead.step(h.right(), 1), d, Detection.Side.RIGHT);
            }
        }
        return out;
    }

    private void add(List<Detection> out, GridMap map, Point p, int d, Detection.Side side) {
        String label = map.labelAt(p);
        if (label == null) return;
        int w = WEIGHT.getOrDefault(label, 2);
        out.add(new Detection(label, d, side, (double) w / d));
    }
}
