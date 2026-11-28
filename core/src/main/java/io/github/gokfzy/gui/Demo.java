package io.github.gokfzy.gui;

import io.github.gokfzy.core.Memory;
import io.github.gokfzy.core.cell.Cell;
import io.github.gokfzy.core.cell.attribute.Data;
import io.github.gokfzy.core.cell.attribute.Pos;
import io.github.gokfzy.impl.gui.GridPanel;
import io.github.gokfzy.run.Run;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;

public class Demo<D extends Data<D>> {
    Run<D> run;
    GridPanel panel;

    public Demo(Run<D> run) { this.run = run; }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Demo");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            panel = new GridPanel();
            panel.setCellClickListener((Pos pos, MouseEvent e) -> {
                Memory<D> memory = run.getMemory();
                D lastData = memory.get(pos).data();
                if (SwingUtilities.isLeftMouseButton(e)) run.getMemory().set(Cell.of(pos, lastData.nextData()));
                else if (SwingUtilities.isRightMouseButton(e)) run.getMemory().set(Cell.of(pos, lastData.empty()));
                drawMemory();
            });

            f.add(panel, BorderLayout.CENTER);

            InputMap im = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = panel.getActionMap();

            im.put(KeyStroke.getKeyStroke("SPACE"), "spacePressed");
            am.put("spacePressed", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    update();
                }
            });

            f.setSize(900, 700);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    public void update() {
        run.update();
        drawMemory();
    }

    public void drawMemory() {
        panel.clearAllCellColor();
        for (Cell<D> cell : run.getMemory()) panel.setCellColor(cell.pos(), cell.data().getColor());
    }
}