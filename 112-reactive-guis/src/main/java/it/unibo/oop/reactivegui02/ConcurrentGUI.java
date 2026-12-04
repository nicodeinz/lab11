package it.unibo.oop.reactivegui02;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import it.unibo.oop.JFrameUtil;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

/**
 * Second example of reactive GUI.
 */
public final class ConcurrentGUI extends JFrame {
    private final JLabel display = new JLabel();

    public ConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.add(display);
        final JButton up = new JButton();
        final JButton down = new JButton();
        final JButton stop = new JButton();

        panel.add(up);
        panel.add(down);
        panel.add(stop);

        final ExecutorService executor = Executors.newSingleThreadExecutor();

        final Agent agent = new Agent();
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private final class Agent implements Runnable {
        private volatile boolean stop;
        private int counter;

        @Override
        public void run() {
        }

        /**
         * External command to stop counting.
         */
        void stopCounting() {
            this.stop = true;
        }
    }
}
