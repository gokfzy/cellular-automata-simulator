# Example

You can use the code below to retrieve the following example:
```bash
git clone https://github.com/gokfzy/cellular-automata-simulator.git
cd cellular-automata-simulator/examples/lifegame/src/main/java/io/github/gokfzy
```

Firstly, you need to implement the `Data` class to customise your cell data and define the empty state:
```java
import io.github.gokfzy.core.cell.attribute.Data;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

// Data that can exist in two states: 'Survival' or 'Death'.
public record lifeGameData(boolean isSurvival) implements Data<lifeGameData> {
    public static lifeGameData of(boolean isSurvival) { return new lifeGameData(isSurvival); }
    // The default is 'Death'.
    @Override
    public @NotNull lifeGameData empty() { return new lifeGameData(false); }
    // Integration with the demo.
    @Override
    public Color getColor() { return isSurvival ? Color.BLACK : Color.WHITE; }
    @Override
    public lifeGameData nextData() { return lifeGameData.of(!isSurvival); }
}
```

Next, you need to subclass the `Run` class to define the update rules:
```java
import io.github.gokfzy.core.Memory;
import io.github.gokfzy.core.cell.Cell;
import io.github.gokfzy.core.enums.NeighborhoodType;
import io.github.gokfzy.core.run.Run;

// Updated Rules for Game of Life.
public class lifeGameRun extends Run<lifeGameData> {
    public lifeGameRun(Memory<lifeGameData> memory) { super(memory); }

    @Override
    public void update() {
        // You need to pass data.empty().
        Memory<lifeGameData> next = new Memory<>(lifeGameData.of(false));
        Memory<lifeGameData> snapshot = memory.copy();
        for (Cell<lifeGameData> cell : memory) {
            next.set(updateCell(cell, snapshot));
            // At the same time, the cells in its neighbourhood must also be updated.
            for (Cell<lifeGameData> neighborCell : snapshot.getNeighborCells(cell.pos(), NeighborhoodType.MOORE)) {
                next.set(updateCell(neighborCell, snapshot));
            }
        }
        memory.copyFrom(next);
    }

    private Cell<lifeGameData> updateCell(Cell<lifeGameData> centerCell, Memory<lifeGameData> memory) {
        // B3/S23, using the Moore neighbourhood.
        int num = memory.getNeighborCells(centerCell.pos(), NeighborhoodType.MOORE).stream().filter(cell -> !cell.data().isEmpty()).toList().size();
        
        if (centerCell.data().isSurvival() && 2 <= num && num <= 3) {
            return new Cell<>(centerCell.pos(), lifeGameData.of(true));
        } else if (num == 3) {
            return new Cell<>(centerCell.pos(), lifeGameData.of(true));
        }
        return new Cell<>(centerCell.pos(), lifeGameData.of(false));
    }
}

```

Finally, define a Main class and run:
```java
import io.github.gokfzy.core.Memory;
import io.github.gokfzy.core.run.Run;
import io.github.gokfzy.gui.Demo;

public class lifeGameMain {
    public static void main(String[] args) {
        Run<lifeGameData> run = new lifeGameRun(new Memory<>(lifeGameData.of(false)));
        // The Demo class is not mandatory.
        Demo<lifeGameData> demo = new Demo<>(run);
        demo.start();
    }
}
```