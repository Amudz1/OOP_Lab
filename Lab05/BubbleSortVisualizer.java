import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Random;

public class BubbleSortVisualizer extends JPanel {
    private final int[] data;
    private int outerIndex;
    private int innerIndex;
    private boolean swappedInPass;
    private boolean sorted;
    private final Timer timer;
    private final JLabel statusLabel;
    private final Random random = new Random();

    public BubbleSortVisualizer(int size, JLabel statusLabel) {
        this.data = new int[size];
        this.statusLabel = statusLabel;
        setPreferredSize(new Dimension(760, 420));
        setBackground(Color.WHITE);

        timer = new Timer(45, e -> stepSort());
        shuffleData();
    }

    public void shuffleData() {
        timer.stop();
        for (int i = 0; i < data.length; i++) {
            data[i] = 20 + random.nextInt(320);
        }
        outerIndex = data.length - 1;
        innerIndex = 0;
        swappedInPass = false;
        sorted = false;
        statusLabel.setText("Массив перемешан. Нажмите Старт.");
        repaint();
    }

    public void startSort() {
        if (!sorted && !timer.isRunning()) {
            statusLabel.setText("Идет сортировка пузырьком...");
            timer.start();
        }
    }

    public void pauseSort() {
        if (timer.isRunning()) {
            timer.stop();
            statusLabel.setText("Пауза.");
        }
    }

    private void stepSort() {
        if (outerIndex <= 0) {
            finishSort();
            return;
        }

        if (innerIndex < outerIndex) {
            if (data[innerIndex] > data[innerIndex + 1]) {
                int temp = data[innerIndex];
                data[innerIndex] = data[innerIndex + 1];
                data[innerIndex + 1] = temp;
                swappedInPass = true;
            }
            innerIndex++;
        } else {
            if (!swappedInPass) {
                finishSort();
                return;
            }
            outerIndex--;
            innerIndex = 0;
            swappedInPass = false;
        }
        repaint();
    }

    private void finishSort() {
        sorted = true;
        outerIndex = 0;
        innerIndex = -1;
        timer.stop();
        statusLabel.setText("Сортировка завершена.");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = 20;
        int barWidth = Math.max(8, (width - 2 * padding) / data.length);
        int gap = 3;

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));

        for (int i = 0; i < data.length; i++) {
            int barHeight = data[i];
            int x = padding + i * barWidth;
            int y = height - padding - barHeight;

            if (sorted || i > outerIndex) {
                g2.setColor(new Color(60, 179, 113));
            } else if (i == innerIndex || i == innerIndex + 1) {
                g2.setColor(new Color(220, 75, 65));
            } else {
                g2.setColor(new Color(70, 130, 180));
            }

            g2.fillRect(x, y, barWidth - gap, barHeight);
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x, y, barWidth - gap, barHeight);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Визуализация сортировки пузырьком");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JLabel status = new JLabel("Готово к запуску");
            BubbleSortVisualizer panel = new BubbleSortVisualizer(30, status);

            JButton startBtn = new JButton("Старт");
            JButton pauseBtn = new JButton("Пауза");
            JButton shuffleBtn = new JButton("Перемешать");

            startBtn.addActionListener(e -> panel.startSort());
            pauseBtn.addActionListener(e -> panel.pauseSort());
            shuffleBtn.addActionListener(e -> panel.shuffleData());

            JPanel controls = new JPanel();
            controls.add(startBtn);
            controls.add(pauseBtn);
            controls.add(shuffleBtn);
            controls.add(status);

            frame.setLayout(new BorderLayout());
            frame.add(panel, BorderLayout.CENTER);
            frame.add(controls, BorderLayout.SOUTH);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
