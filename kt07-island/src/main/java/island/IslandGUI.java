package island;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

// графический интерфейс на swing
public class IslandGUI extends JFrame {

    private final Simulation sim;
    private final MapPanel mapPanel;
    private final JLabel tickLabel;
    private final JLabel totalLabel;
    private final JTextArea statsArea;
    private final JButton btnStart;
    private final JButton btnPause;
    private final JButton btnReset;
    private final JSlider speedSlider;

    // приоритет кого рисовать на клетке
    private static final String[] PRIORITY = {
            "Медведь", "Буйвол", "Волк", "Орел", "Лошадь", "Олень",
            "Кабан", "Лиса", "Удав", "Коза", "Овца", "Утка",
            "Кролик", "Мышь", "Гусеница"
    };

    public IslandGUI() {
        super("Остров — симуляция");
        sim = new Simulation();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // ---- верхняя панель кнопок ----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(new Color(30, 30, 36));

        btnStart = makeBtn("Старт", new Color(46, 160, 67));
        btnPause = makeBtn("Пауза", new Color(210, 150, 40));
        btnPause.setEnabled(false);
        btnReset = makeBtn("Сброс", new Color(180, 60, 60));

        JLabel speedLbl = new JLabel("Скорость:");
        speedLbl.setForeground(Color.LIGHT_GRAY);
        speedSlider = new JSlider(50, 1000, Config.TICK_DURATION_MS);
        speedSlider.setPreferredSize(new Dimension(160, 30));
        speedSlider.setBackground(new Color(30, 30, 36));
        JLabel speedVal = new JLabel(Config.TICK_DURATION_MS + " мс");
        speedVal.setForeground(Color.WHITE);

        top.add(btnStart);
        top.add(btnPause);
        top.add(btnReset);
        top.add(Box.createHorizontalStrut(20));
        top.add(speedLbl);
        top.add(speedSlider);
        top.add(speedVal);

        // ---- карта ----
        mapPanel = new MapPanel();
        mapPanel.setBackground(new Color(20, 22, 28));

        // ---- правая панель статистики ----
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(new Color(28, 30, 38));
        right.setBorder(new EmptyBorder(12, 12, 12, 12));
        right.setPreferredSize(new Dimension(260, 0));

        tickLabel = new JLabel("Такт: 0");
        tickLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        tickLabel.setForeground(new Color(100, 200, 255));
        tickLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalLabel = new JLabel("Животных: 0");
        totalLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        statsArea.setBackground(new Color(22, 24, 30));
        statsArea.setForeground(new Color(220, 220, 220));
        statsArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(statsArea);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setPreferredSize(new Dimension(240, 400));

        JLabel legendTitle = new JLabel("Легенда");
        legendTitle.setForeground(Color.LIGHT_GRAY);
        legendTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel legend = buildLegend();
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);

        right.add(tickLabel);
        right.add(Box.createVerticalStrut(6));
        right.add(totalLabel);
        right.add(Box.createVerticalStrut(12));
        right.add(scroll);
        right.add(Box.createVerticalStrut(12));
        right.add(legendTitle);
        right.add(Box.createVerticalStrut(6));
        right.add(legend);

        // ---- сборка ----
        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(mapPanel, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);

        // ---- обработчики ----
        btnStart.addActionListener(e -> {
            sim.start();
            btnStart.setEnabled(false);
            btnPause.setEnabled(true);
            btnPause.setText("Пауза");
        });

        btnPause.addActionListener(e -> {
            if (sim.isPaused()) {
                sim.resume();
                btnPause.setText("Пауза");
            } else {
                sim.pause();
                btnPause.setText("Продолжить");
            }
        });

        btnReset.addActionListener(e -> {
            sim.reset();
            btnStart.setEnabled(true);
            btnPause.setEnabled(false);
            btnPause.setText("Пауза");
            updateUI();
        });

        speedSlider.addChangeListener(e -> {
            int v = speedSlider.getValue();
            speedVal.setText(v + " мс");
            sim.setTickMs(v);
        });

        // колбэк после каждого такта — обновляем gui в edt
        sim.setOnTick(s -> SwingUtilities.invokeLater(this::updateUI));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sim.stop();
            }
        });

        // начальное состояние (пустой остров до старта)
        updateUI();
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildLegend() {
        JPanel p = new JPanel(new GridLayout(0, 2, 4, 2));
        p.setOpaque(false);
        String[] names = {
                "Волк", "Удав", "Лиса", "Медведь", "Орел",
                "Лошадь", "Олень", "Кролик", "Мышь", "Коза",
                "Овца", "Кабан", "Буйвол", "Утка", "Гусеница", "Растения"
        };
        for (String n : names) {
            JLabel lb = new JLabel(" " + Config.SYMBOLS.getOrDefault(n, "?") + " " + n);
            lb.setForeground(colorOf(n));
            lb.setFont(new Font("Monospaced", Font.BOLD, 12));
            p.add(lb);
        }
        return p;
    }

    private void updateUI() {
        tickLabel.setText("Такт: " + sim.getTick());
        totalLabel.setText("Животных: " + sim.getIsland().totalAliveAnimals());

        Map<String, Integer> st = sim.getIsland().getStats();
        StringBuilder sb = new StringBuilder();
        String[] order = {
                "Волк", "Удав", "Лиса", "Медведь", "Орел",
                "Лошадь", "Олень", "Кролик", "Мышь", "Коза",
                "Овца", "Кабан", "Буйвол", "Утка", "Гусеница", "Растения"
        };
        for (String n : order) {
            int c = st.getOrDefault(n, 0);
            if (c > 0 || n.equals("Растения")) {
                sb.append(String.format("%-10s %5d%n", n, c));
            }
        }
        statsArea.setText(sb.toString());
        mapPanel.repaint();
    }

    // цвет животного для отрисовки
    static Color colorOf(String name) {
        switch (name) {
            case "Волк":      return new Color(220, 50, 50);
            case "Удав":      return new Color(180, 40, 40);
            case "Лиса":      return new Color(230, 140, 30);
            case "Медведь":   return new Color(160, 60, 200);
            case "Орел":      return new Color(240, 200, 40);
            case "Лошадь":    return new Color(50, 180, 80);
            case "Олень":     return new Color(40, 150, 60);
            case "Кролик":    return new Color(40, 180, 200);
            case "Мышь":      return new Color(130, 130, 130);
            case "Коза":      return new Color(60, 200, 90);
            case "Овца":      return new Color(220, 220, 220);
            case "Кабан":     return new Color(200, 160, 50);
            case "Буйвол":    return new Color(50, 100, 200);
            case "Утка":      return new Color(40, 200, 220);
            case "Гусеница":  return new Color(80, 160, 60);
            case "Растения":  return new Color(30, 120, 50);
            default:          return new Color(40, 42, 50);
        }
    }

    // панель с картой
    class MapPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Island island = sim.getIsland();
            int cols = Config.WIDTH;
            int rows = Config.HEIGHT;

            int pad = 8;
            int availW = getWidth() - pad * 2;
            int availH = getHeight() - pad * 2;
            int cell = Math.min(availW / cols, availH / rows);
            if (cell < 4) cell = 4;

            int mapW = cell * cols;
            int mapH = cell * rows;
            int ox = pad + (availW - mapW) / 2;
            int oy = pad + (availH - mapH) / 2;

            // фон
            g2.setColor(new Color(18, 20, 26));
            g2.fillRect(0, 0, getWidth(), getHeight());

            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    Cell c = island.getCell(x, y);
                    String who = "пусто";

                    boolean found = false;
                    for (String type : PRIORITY) {
                        if (c.countOfType(type) > 0) {
                            who = type;
                            found = true;
                            break;
                        }
                    }
                    if (!found && c.getPlants() > 0) {
                        who = "Растения";
                    }

                    int px = ox + x * cell;
                    int py = oy + y * cell;

                    g2.setColor(colorOf(who));
                    g2.fillRect(px, py, cell, cell);

                    // тонкая сетка
                    g2.setColor(new Color(0, 0, 0, 40));
                    g2.drawRect(px, py, cell, cell);

                    // буква если клетка достаточно большая
                    if (cell >= 12 && !who.equals("пусто") && !who.equals("Растения")) {
                        String sym = Config.SYMBOLS.getOrDefault(who, "?");
                        g2.setColor(Color.BLACK);
                        g2.setFont(new Font("Monospaced", Font.BOLD, Math.max(9, cell - 6)));
                        FontMetrics fm = g2.getFontMetrics();
                        int tx = px + (cell - fm.stringWidth(sym)) / 2;
                        int ty = py + (cell + fm.getAscent() - fm.getDescent()) / 2;
                        g2.drawString(sym, tx, ty);
                    }
                }
            }

            // рамка
            g2.setColor(new Color(60, 65, 80));
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(ox - 1, oy - 1, mapW + 1, mapH + 1);
        }
    }

    public static void main(String[] args) {
        // чуть меньше карта чтобы влезло красиво
        Config.WIDTH = 35;
        Config.HEIGHT = 20;
        Config.TICK_DURATION_MS = 250;

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            IslandGUI gui = new IslandGUI();
            gui.setVisible(true);
        });
    }
}
