package navassist.ui;

import navassist.core.Navigator;
import navassist.model.GridMap;
import navassist.model.MapFactory;
import navassist.model.MovingObstacle;
import navassist.model.Point;
import navassist.sensing.SimulatedDetector;
import navassist.speech.SpeechOutput;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Swing visualisation: click a cell to set the destination and watch the guidance. */
public class SimulatorFrame extends JFrame {
    private static final int CS = 34;

    private Navigator nav;
    private final SpeechOutput speech;
    private final JTextArea log = new JTextArea(7, 40);
    private final JPanel canvas;
    private Timer timer;

    public SimulatorFrame(boolean voice) {
        super("AI Navigation Assistant for the Visually Impaired - Simulator");
        this.speech = new SpeechOutput(voice);
        reset();

        canvas = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                draw((Graphics2D) g);
            }
        };
        GridMap m = nav.map();
        canvas.setPreferredSize(new Dimension(m.width() * CS, m.height() * CS));
        canvas.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                Point p = new Point(e.getX() / CS, e.getY() / CS);
                if (nav.map().isBlocked(p)) { say("That location is blocked."); return; }
                nav.setGoal(p);
                say("New destination set.");
            }
        });

        log.setEditable(false);
        JButton pause = new JButton("Pause");
        pause.addActionListener(e -> {
            if (timer.isRunning()) { timer.stop(); pause.setText("Resume"); }
            else { timer.start(); pause.setText("Pause"); }
        });
        JButton restart = new JButton("Restart");
        restart.addActionListener(e -> { reset(); log.setText(""); canvas.repaint(); });
        JPanel bar = new JPanel();
        bar.add(pause);
        bar.add(restart);
        bar.add(new JLabel("Click any free cell to choose a destination"));

        setLayout(new BorderLayout());
        add(canvas, BorderLayout.CENTER);
        add(new JScrollPane(log), BorderLayout.SOUTH);
        add(bar, BorderLayout.NORTH);
        pack();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        timer = new Timer(700, e -> {
            for (String s : nav.tick()) say(s);
            canvas.repaint();
        });
        timer.start();
    }

    private void reset() {
        GridMap map = MapFactory.createDefault();
        nav = new Navigator(map, new SimulatedDetector(), System.nanoTime());
        nav.setGoal(map.goal());
    }

    private void say(String s) {
        speech.speak(s);
        log.append(s + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    private void draw(Graphics2D g) {
        GridMap m = nav.map();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int y = 0; y < m.height(); y++) {
            for (int x = 0; x < m.width(); x++) {
                switch (m.cellAt(new Point(x, y))) {
                    case WALL: g.setColor(new Color(60, 60, 70)); break;
                    case POLE: g.setColor(new Color(150, 110, 60)); break;
                    case VEHICLE: g.setColor(new Color(90, 130, 190)); break;
                    case STAIRS: g.setColor(new Color(200, 80, 80)); break;
                    default: g.setColor(new Color(245, 245, 240)); break;
                }
                g.fillRect(x * CS, y * CS, CS, CS);
                g.setColor(new Color(220, 220, 215));
                g.drawRect(x * CS, y * CS, CS, CS);
            }
        }
        g.setColor(new Color(240, 200, 40));
        for (Point p : nav.path()) g.fillOval(p.x * CS + CS / 2 - 4, p.y * CS + CS / 2 - 4, 8, 8);

        if (nav.goal() != null) {
            g.setColor(new Color(40, 170, 80));
            g.fillRect(nav.goal().x * CS + 6, nav.goal().y * CS + 6, CS - 12, CS - 12);
        }
        g.setColor(new Color(240, 140, 30));
        for (MovingObstacle o : m.movers()) g.fillOval(o.pos.x * CS + 5, o.pos.y * CS + 5, CS - 10, CS - 10);

        // user: triangle pointing in heading direction
        Point u = nav.position();
        int cx = u.x * CS + CS / 2, cy = u.y * CS + CS / 2, r = CS / 2 - 4;
        int dx = nav.heading().dx, dy = nav.heading().dy;
        int[] xs = {cx + dx * r, cx - dx * r / 2 - dy * r, cx - dx * r / 2 + dy * r};
        int[] ys = {cy + dy * r, cy - dy * r / 2 + dx * r, cy - dy * r / 2 - dx * r};
        g.setColor(new Color(30, 90, 230));
        g.fillPolygon(xs, ys, 3);
    }
}
