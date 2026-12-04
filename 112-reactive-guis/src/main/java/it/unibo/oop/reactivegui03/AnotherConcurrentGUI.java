package it.unibo.oop.reactivegui03;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

/**
 * Third experiment with reactive gui.
 */
public final class AnotherConcurrentGUI extends JFrame {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(AnotherConcurrentGUI.class);
    private final JLabel display = new JLabel();
    private final JButton up = new JButton("UP");
    private final JButton down = new JButton("DOWN");
    private final JButton stop = new JButton("STOP");

    public AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.add(display);

        panel.add(up);
        panel.add(down);
        panel.add(stop);

        this.getContentPane().add(panel);
        this.setVisible(true);

        final Agent agent = new Agent();
        final StopperAgent stopper = new StopperAgent(agent);

        final ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(agent);
        executor.submit(stopper);
        executor.shutdown();

        down.addActionListener(e -> agent.down());
        up.addActionListener(e -> agent.up());
        stop.addActionListener(e -> {
            agent.stopCounting();
            disableButtons();
        });
    }

    private final class Agent implements Runnable {
        private volatile boolean stop;
        private volatile boolean verse = true;
        private int counter;

        @Override
        public void run() {
            while (!this.stop) {
                try {
                    // The EDT doesn't access `counter` anymore, it doesn't need to be volatile
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> AnotherConcurrentGUI.this.display.setText(nextText));
                    this.counter += this.verse ? 1 : -1;
                    Thread.sleep(100);
                } catch (InvocationTargetException | InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
            }
        }

        void down() {
            this.verse = false;
        }

        void up() {
            this.verse = true;
        }

        /**
         * External command to stop counting.
         */
        void stopCounting() {
            this.stop = true;
        }
    }

    private final class StopperAgent implements Runnable {
        private final Agent target;

        StopperAgent(final Agent target) {
            this.target = target;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(10000);
                this.target.stopCounting();
                SwingUtilities.invokeAndWait(AnotherConcurrentGUI.this::disableButtons);
            } catch (InvocationTargetException | InterruptedException ex) {
                LOGGER.error(ex.getMessage(), ex);
            }
        }
    }

    private void disableButtons() {
        this.up.setEnabled(false);
        this.down.setEnabled(false);
        this.stop.setEnabled(false);
    }
}
