// Save as SortingVisualizer.java
import java.awt.*;
import java.util.*;
import javax.swing.*;

public class SortingVisualizer extends JPanel {
    private int[] array;
    private int[] colors; // 0 = normal, 1 = comparing, 2 = swapping, 3 = pivot
    private int size = 100;
    private int delay = 10; // ms
    private volatile boolean running = false;
    private Thread worker;

    private JComboBox<String> algoBox;
    private JSlider sizeSlider;
    private JSlider speedSlider;
    private JButton shuffleBtn;
    private JButton startBtn;
    private JButton stopBtn;

    public SortingVisualizer() {
        setPreferredSize(new Dimension(800, 400));
        setBackground(Color.BLACK);

        JPanel controls = new JPanel();
        controls.setLayout(new FlowLayout(FlowLayout.LEFT));

        algoBox = new JComboBox<>(new String[]{"Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort", "Quick Sort"});
        sizeSlider = new JSlider(10, 300, size);
        speedSlider = new JSlider(0, 1000, delay);
        shuffleBtn = new JButton("Shuffle");
        startBtn = new JButton("Start");
        stopBtn = new JButton("Stop");

        controls.add(new JLabel("Algorithm:"));
        controls.add(algoBox);
        controls.add(new JLabel("Size:"));
        controls.add(sizeSlider);
        controls.add(new JLabel("Delay(ms):"));
        controls.add(speedSlider);
        controls.add(shuffleBtn);
        controls.add(startBtn);
        controls.add(stopBtn);

        JFrame frame = new JFrame("Sorting Visualizer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(controls, BorderLayout.NORTH);
        frame.add(this, BorderLayout.CENTER);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        sizeSlider.addChangeListener(e -> {
            size = sizeSlider.getValue();
            resetArray();
            repaint();
        });

        speedSlider.addChangeListener(e -> {
            delay = speedSlider.getValue();
        });

        shuffleBtn.addActionListener(e -> {
            stopWorker();
            shuffleArray();
            repaint();
        });

        startBtn.addActionListener(e -> {
            if (!running) {
                running = true;
                startWorker();
            }
        });

        stopBtn.addActionListener(e -> stopWorker());

        resetArray();
    }

    private void resetArray() {
        array = new int[size];
        colors = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = i + 1;
            colors[i] = 0;
        }
        shuffleArray();
    }

    private void shuffleArray() {
        Random rnd = new Random();
        for (int i = 0; i < array.length; i++) {
            int j = rnd.nextInt(array.length);
            int tmp = array[i];
            array[i] = array[j];
            array[j] = tmp;
        }
    }

    private void startWorker() {
        String algo = (String) algoBox.getSelectedItem();
        worker = new Thread(() -> {
            try {
                switch (algo) {
                    case "Bubble Sort":
                        bubbleSort();
                        break;
                    case "Selection Sort":
                        selectionSort();
                        break;
                    case "Insertion Sort":
                        insertionSort();
                        break;
                    case "Merge Sort":
                        mergeSort(0, array.length - 1);
                        break;
                    case "Quick Sort":
                        quickSort(0, array.length - 1);
                        break;
                }
            } catch (InterruptedException ex) {
                // stopped
            } finally {
                running = false;
                clearColors();
                repaint();
            }
        });
        worker.start();
    }

    private void stopWorker() {
        running = false;
        if (worker != null && worker.isAlive()) {
            worker.interrupt();
        }
    }

    private void clearColors() {
        if (colors == null) return;
        Arrays.fill(colors, 0);
    }

    private void sleep() throws InterruptedException {
        int d = Math.max(0, delay);
        Thread.sleep(d);
        if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
    }

    private void bubbleSort() throws InterruptedException {
        int n = array.length;
        for (int i = 0; i < n - 1 && running; i++) {
            for (int j = 0; j < n - i - 1 && running; j++) {
                colors[j] = 1; colors[j+1] = 1;
                repaint();
                sleep();
                if (array[j] > array[j + 1]) {
                    colors[j] = 2; colors[j+1] = 2;
                    int tmp = array[j]; array[j] = array[j+1]; array[j+1] = tmp;
                    repaint();
                    sleep();
                }
                colors[j] = 0; colors[j+1] = 0;
            }
        }
    }

    private void selectionSort() throws InterruptedException {
        int n = array.length;
        for (int i = 0; i < n - 1 && running; i++) {
            int min = i;
            colors[min] = 3;
            for (int j = i + 1; j < n && running; j++) {
                colors[j] = 1;
                repaint();
                sleep();
                if (array[j] < array[min]) {
                    colors[min] = 0;
                    min = j;
                    colors[min] = 3;
                } else {
                    colors[j] = 0;
                }
            }
            if (min != i) {
                colors[i] = 2; colors[min] = 2;
                int tmp = array[i]; array[i] = array[min]; array[min] = tmp;
                repaint();
                sleep();
                colors[i] = 0; colors[min] = 0;
            } else {
                colors[i] = 0;
            }
        }
    }

    private void insertionSort() throws InterruptedException {
        int n = array.length;
        for (int i = 1; i < n && running; i++) {
            int key = array[i];
            int j = i - 1;
            colors[i] = 1; repaint(); sleep();
            while (j >= 0 && array[j] > key && running) {
                colors[j] = 2; colors[j+1] = 2; repaint(); sleep();
                array[j+1] = array[j];
                colors[j] = 0; colors[j+1] = 0;
                j = j - 1;
            }
            array[j+1] = key;
            repaint(); sleep();
        }
    }

    private void mergeSort(int l, int r) throws InterruptedException {
        if (l >= r || !running) return;
        int m = (l + r) / 2;
        mergeSort(l, m);
        mergeSort(m + 1, r);
        merge(l, m, r);
    }

    private void merge(int l, int m, int r) throws InterruptedException {
        int n1 = m - l + 1;
        int n2 = r - m;
        int[] L = new int[n1];
        int[] R = new int[n2];
        for (int i = 0; i < n1; ++i) L[i] = array[l + i];
        for (int j = 0; j < n2; ++j) R[j] = array[m + 1 + j];
        int i = 0, j = 0;
        int k = l;
        while (i < n1 && j < n2 && running) {
            colors[k] = 1; repaint(); sleep();
            if (L[i] <= R[j]) {
                array[k] = L[i++];
            } else {
                array[k] = R[j++];
            }
            colors[k] = 0; k++;
        }
        while (i < n1 && running) {
            colors[k] = 1; repaint(); sleep();
            array[k++] = L[i++];
            colors[k-1] = 0;
        }
        while (j < n2 && running) {
            colors[k] = 1; repaint(); sleep();
            array[k++] = R[j++];
            colors[k-1] = 0;
        }
    }

    private void quickSort(int low, int high) throws InterruptedException {
        if (low < high && running) {
            int pi = partition(low, high);
            quickSort(low, pi - 1);
            quickSort(pi + 1, high);
        }
    }

    private int partition(int low, int high) throws InterruptedException {
        int pivot = array[high];
        colors[high] = 3;
        int i = (low - 1);
        for (int j = low; j <= high - 1 && running; j++) {
            colors[j] = 1; repaint(); sleep();
            if (array[j] < pivot) {
                i++;
                colors[i] = 2; colors[j] = 2;
                int tmp = array[i]; array[i] = array[j]; array[j] = tmp;
                repaint(); sleep();
                colors[i] = 0; colors[j] = 0;
            } else {
                colors[j] = 0;
            }
        }
        int tmp = array[i+1]; array[i+1] = array[high]; array[high] = tmp;
        colors[high] = 0;
        repaint(); sleep();
        return i+1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (array == null) return;
        int w = getWidth();
        int h = getHeight();
        int barWidth = Math.max(1, w / array.length);
        for (int i = 0; i < array.length; i++) {
            int val = array[i];
            int x = i * barWidth;
            int barHeight = (int) ((val / (double) array.length) * (h - 20));
            int y = h - barHeight;
            switch (colors[i]) {
                case 1: g.setColor(Color.CYAN); break;
                case 2: g.setColor(Color.ORANGE); break;
                case 3: g.setColor(Color.MAGENTA); break;
                default: g.setColor(Color.WHITE); break;
            }
            g.fillRect(x, y, barWidth, barHeight);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SortingVisualizer::new);
    }
}
