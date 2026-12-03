package navassist;

import navassist.core.Navigator;
import navassist.model.GridMap;
import navassist.model.MapFactory;
import navassist.model.MovingObstacle;
import navassist.model.Point;
import navassist.sensing.SimulatedDetector;
import navassist.speech.SpeechOutput;
import navassist.ui.SimulatorFrame;
import javax.swing.SwingUtilities;
import java.util.Arrays;
import java.util.List;

/**
 * Entry point.
 *   java -jar NavAssist.jar            -> GUI simulator
 *   java -jar NavAssist.jar --cli      -> console simulation (add --map to print the grid)
 *   add --voice to enable text-to-speech
 */
public class Main {
    public static void main(String[] args) throws Exception {
        List<String> a = Arrays.asList(args);
        boolean voice = a.contains("--voice");

        if (a.contains("--cli")) {
            runCli(voice, a.contains("--map"));
        } else {
            SwingUtilities.invokeLater(() -> new SimulatorFrame(voice).setVisible(true));
        }
    }

    private static void runCli(boolean voice, boolean showMap) throws InterruptedException {
        GridMap map = MapFactory.createDefault();
        Navigator nav = new Navigator(map, new SimulatedDetector(), 42);
        SpeechOutput speech = new SpeechOutput(voice);
        nav.setGoal(map.goal());
        speech.speak("Navigation started.");

        for (int i = 0; i < 300 && !nav.arrived(); i++) {
            for (String s : nav.tick()) speech.speak(s);
            if (showMap) printMap(nav);
            Thread.sleep(voice ? 1500 : 50);
        }
        if (!nav.arrived()) speech.speak("Navigation stopped before reaching the destination.");
        System.out.println("Steps walked: " + nav.stepsWalked());
    }

    private static void printMap(Navigator nav) {
        GridMap m = nav.map();
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < m.height(); y++) {
            for (int x = 0; x < m.width(); x++) {
                Point p = new Point(x, y);
                char c = '.';
                if (m.cellAt(p) != navassist.model.Cell.FREE) c = m.cellAt(p).label.charAt(0) == 'w' ? '#' : m.cellAt(p).label.toUpperCase().charAt(0);
                if (nav.path().contains(p)) c = '*';
                if (nav.goal() != null && nav.goal().equals(p)) c = 'D';
                for (MovingObstacle o : m.movers()) if (o.pos.equals(p)) c = 'o';
                if (nav.position().equals(p)) c = '@';
                sb.append(c);
            }
            sb.append('\n');
        }
        System.out.println(sb);
    }
}
