package io.github.gokfzy.gui;

import io.github.gokfzy.core.Memory;
import io.github.gokfzy.core.cell.Cell;
import io.github.gokfzy.core.cell.attribute.Data;
import io.github.gokfzy.core.cell.attribute.Pos;
import io.github.gokfzy.impl.gui.GridPanel;
import io.github.gokfzy.core.run.Run;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;

/**
 * Run the cellular automaton.
 * @param <D> Classes that implement Data should be consistent with the other "&lt;D&gt;".
 * @author Gokfzy
 * @since 1.0.0
 */
public class Demo<D extends Data<D>> {
    private final Run<D> run;
    private final GridPanel panel;
    private final JFrame frame = new JFrame("Demo");

    private int width = 900;
    private int height = 700;

    private KeyStroke updateKey = KeyStroke.getKeyStroke("SPACE");

    /**
     * Creates a new <code>Demo</code>.
     * @param run <code>Run</code> instance associated with it.
     * @since 1.0.0
     */
    public Demo(Run<D> run) {
        this.run = run;
        this.panel = new GridPanel();
        panel.setCellClickListener((Pos pos, MouseEvent e) -> {
            Memory<D> memory = run.getMemory();
            D lastData = memory.get(pos).data();
            if (SwingUtilities.isLeftMouseButton(e)) run.getMemory().set(Cell.of(pos, lastData.nextData()));
            else if (SwingUtilities.isRightMouseButton(e)) run.getMemory().set(Cell.of(pos, lastData.empty()));
            drawMemory();
        });
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel, BorderLayout.CENTER);
        frame.setLocationRelativeTo(null);
        frame.setSize(width, height);
    }

    /**
     * Show the <code>Demo</code>.
     * @since 1.0.0
     */
    public void start() {
        SwingUtilities.invokeLater(() -> {
            InputMap im = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = panel.getActionMap();

            im.put(updateKey, "update");
            am.put("update", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) { update(); }
            });

            frame.setVisible(true);
        });
    }

    /**
     * Updates.
     * @since 1.0.0
     */
    public void update() {
        run.update();
        drawMemory();
    }

    /**
     * Draws the <code>Memory</code>.
     * @since 1.0.1
     */
    public void drawMemory() {
        panel.clearAllCellColor();
        for (Cell<D> cell : run.getMemory()) panel.setCellColor(cell.pos(), cell.data().getColor());
    }

    /**
     * Sets the height.
     * @param height Height;
     * @since 1.0.1
     */
    public void setHeight(int height) { this.height = height; }

    /**
     * Sets the width.
     * @param width Width.
     * @since 1.0.1
     */
    public void setWidth(int width) { this.width = width; }

    /**
     * Sets up a key for updates.
     * @param updateKey A <code>KeyStroke</code>.
     * @since 1.0.1
     */
    public void setUpdateKey(KeyStroke updateKey) { this.updateKey = updateKey; }
}