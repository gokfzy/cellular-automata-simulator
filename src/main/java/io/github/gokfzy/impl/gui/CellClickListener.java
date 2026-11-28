package io.github.gokfzy.impl.gui;

import io.github.gokfzy.core.cell.attribute.Pos;

import java.awt.event.MouseEvent;

@FunctionalInterface
public interface CellClickListener {
    void cellClicked(Pos pos, MouseEvent e);
}
