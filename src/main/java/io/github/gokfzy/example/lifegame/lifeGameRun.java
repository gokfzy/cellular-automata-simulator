package io.github.gokfzy.example.lifegame;

import io.github.gokfzy.core.Memory;
import io.github.gokfzy.core.cell.Cell;
import io.github.gokfzy.core.enums.NeighborhoodType;
import io.github.gokfzy.run.Run;

public class lifeGameRun extends Run<lifeGameData> {
    public lifeGameRun(Memory<lifeGameData> memory) { super(memory); }

    @Override
    public void update() {
        Memory<lifeGameData> next = new Memory<>(lifeGameData.of(false));
        Memory<lifeGameData> snapshot = memory.copy();
        for (Cell<lifeGameData> cell : memory) {
            next.set(updateCell(cell, snapshot));
            for (Cell<lifeGameData> neighborCell : snapshot.getNeighborCells(cell.pos(), NeighborhoodType.MOORE)) {
                next.set(updateCell(neighborCell, snapshot));
            }
        }
        memory.copyFrom(next);
    }

    private Cell<lifeGameData> updateCell(Cell<lifeGameData> centerCell, Memory<lifeGameData> memory) {
        int num = memory.getNeighborCells(centerCell.pos(), NeighborhoodType.MOORE).stream().filter(cell -> !cell.data().isEmpty()).toList().size();
        if (centerCell.data().isSurvival() && 2 <= num && num <= 3) {
            return new Cell<>(centerCell.pos(), lifeGameData.of(true));
        } else if (num == 3) {
            return new Cell<>(centerCell.pos(), lifeGameData.of(true));
        }
        return new Cell<>(centerCell.pos(), lifeGameData.of(false));
    }
}
