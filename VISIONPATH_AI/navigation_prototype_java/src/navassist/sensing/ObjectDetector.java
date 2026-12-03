package navassist.sensing;

import navassist.model.GridMap;
import navassist.model.Heading;
import navassist.model.Point;
import java.util.List;

/**
 * Perception interface. The bundled SimulatedDetector reads the simulated map.
 * To use a real camera + AI model (YOLO / TensorFlow Lite / ONNX), implement this
 * interface and convert model outputs (class, bounding box, depth) to Detection objects.
 */
public interface ObjectDetector {
    List<Detection> detect(GridMap map, Point user, Heading heading);
}
