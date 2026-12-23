package com.unibo.diottanax.reactive;

import com.formdev.flatlaf.FlatIntelliJLaf;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Minimal Swing + RxJava demo: an Observable emitting integers on Schedulers.io(),
 * observed by a GUI that can start and stop (dispose) the stream at any time.
 */
public class ReactiveCounterGuiDemo {

    private Disposable currentSubscription;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReactiveCounterGuiDemo().showGui());
    }

    /**
     * Cold Observable that emits sequential integers on an I/O thread
     * and stops cooperatively as soon as the downstream disposes it.
     */
    private Observable<Integer> integerEmitter() {
        return Observable.<Integer>create(emitter -> {
                    int counter = 0;
                    System.out.println(
                            "[Emitter] Started on " + Thread.currentThread().getName());
                    while (!emitter.isDisposed()) {
                        emitter.onNext(counter++);
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            // RxJava interrupts the thread on dispose if needed; exit cleanly.
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                    System.out.println("[Emitter] Stopped at counter = " + counter);
                })
                .subscribeOn(Schedulers.io())
                .observeOn(Schedulers.computation());
    }

    private void showGui() {
        FlatIntelliJLaf.setup();
        final var frame = new JFrame("RxJava Integer Emitter Demo");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(360, 180);
        frame.setLocationRelativeTo(null);

        final var valueLabel = new JLabel("Value: -", SwingConstants.CENTER);
        valueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));

        final var statusLabel = new JLabel("Status: Idle", SwingConstants.CENTER);
        final var startButton = new JButton("Start");
        final var stopButton = new JButton("Stop");
        stopButton.setEnabled(false);

        startButton.addActionListener(e -> {
            startButton.setEnabled(false);
            stopButton.setEnabled(true);
            statusLabel.setText("Status: Running...");

            currentSubscription = integerEmitter()
                    .subscribe(
                            value -> SwingUtilities.invokeLater(() -> valueLabel.setText("Value: " + value)),
                            err -> SwingUtilities.invokeLater(() -> {
                                statusLabel.setText("Status: Error (" + err.getMessage() + ")");
                                startButton.setEnabled(true);
                                stopButton.setEnabled(false);
                            }),
                            () -> SwingUtilities.invokeLater(() -> {
                                statusLabel.setText("Status: Completed");
                                startButton.setEnabled(true);
                                stopButton.setEnabled(false);
                            }));
        });

        stopButton.addActionListener(e -> {
            disposeActiveSubscription();
            statusLabel.setText("Status: Stopped");
            startButton.setEnabled(true);
            stopButton.setEnabled(false);
        });

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disposeActiveSubscription();
            }
        });

        final var buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttonsPanel.add(startButton);
        buttonsPanel.add(stopButton);

        final var root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(statusLabel, BorderLayout.NORTH);
        root.add(valueLabel, BorderLayout.CENTER);
        root.add(buttonsPanel, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.pack();
        frame.setVisible(true);
    }

    private void disposeActiveSubscription() {
        if (currentSubscription != null && !currentSubscription.isDisposed()) {
            currentSubscription.dispose();
        }
    }
}
