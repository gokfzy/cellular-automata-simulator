package io.github.gokfzy.core;

import io.github.gokfzy.core.cell.Cell;
import io.github.gokfzy.core.cell.attribute.Data;
import io.github.gokfzy.core.cell.attribute.Pos;
import io.github.gokfzy.core.enums.NeighborhoodType;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * CA’s memory.
 * @param <D> Classes that implement Data should be consistent with the other "&lt;D&gt;".
 * @author Gokfzy
 * @since 1.0.0
 */
public final class Memory<D extends Data<D>> implements Iterable<Cell<D>> {

    private volatile Map<Pos, D> blockMap;
    private final D emptyData;

    /**
     * Creates a new, empty <code>Memory</code>.
     * @since 1.0.0
     * @param emptyData It is usually<code>data.empty()</code>
     */
    public Memory(D emptyData) {
        blockMap = new ConcurrentHashMap<>();
        this.emptyData = emptyData;
    }

    /**
     * Creates a new memory using data from an existing memory.
     * @since 1.0.0
     * @param memory Existing memory.
     */
    public Memory(Memory<D> memory) {
        setBlockMap(memory.getBlockMap());
        this.emptyData = memory.emptyData;
    }

    /**
     * Returns the data corresponding to these coordinates.
     * @since 1.0.0
     * @param pos A <code>Pos</code>
     * @return The data corresponding to these coordinates.
     */
    public Cell<D> get(Pos pos) {
        D v = blockMap.get(pos);
        return v == null ? Cell.of(pos, emptyData) : Cell.of(pos, v);
    }

    /**
     * Sets a cell.
     * @since 1.0.0
     * @param cell The cell to be set.
     */
    public void set(Cell<D> cell) {
        if (cell.data().isEmpty()) blockMap.remove(cell.pos());
        else blockMap.put(cell.pos(), cell.data());
    }

    private Map<Pos, D> getBlockMap() { return Map.copyOf(blockMap); }

    private void setBlockMap(Map<Pos, D> newDataMap) {
        Map<Pos, D> copy = new ConcurrentHashMap<>();
        newDataMap.forEach((pos, data) -> {
            if (data != null && !data.isEmpty()) copy.put(pos, data);
        });
        this.blockMap = copy;
    }

    /**
     * Returns a new memory using the data from this.
     * @since 1.0.0
     * @return a new memory using the data from this.
     */
    public Memory<D> copy() { return new Memory<>(this); }

    /**
     * Copy data from a Memory to itself.
     * @since 1.0.0
     * @param memory A <code>Memory</code>.
     */
    public void copyFrom(Memory<D> memory) { setBlockMap(memory.getBlockMap()); }

    /**
     * Return to the cell within the neighbourhood.
     * @since 1.0.0
     * @param pos Centre coordinates.
     * @param type A <code>NeighborhoodType</code>.
     * @return The cell within the neighbourhood.
     */
    public List<Cell<D>> getNeighborCells(Pos pos, NeighborhoodType type) {
        List<Pos> posList = pos.getNeighborCoordinates(type);
        List<D> dataList = posList.stream()
                .map(this::get)
                .map(Cell::data)
                .toList();
        return IntStream.range(0, posList.size())
                .mapToObj(i -> Cell.of(posList.get(i), dataList.get(i)))
                .toList();
    }

    @Override
    public @NotNull Iterator<Cell<D>> iterator() {
        Iterator<Map.Entry<Pos, D>> it = blockMap.entrySet().iterator();
        return new Iterator<>() {
            @Override public boolean hasNext() { return it.hasNext(); }
            @Override public Cell<D> next() {
                Map.Entry<Pos, D> e = it.next();
                return Cell.of(e.getKey(), e.getValue());
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("======================================\n");
        for (Map.Entry<Pos, D> e : blockMap.entrySet()) sb.append(e.getKey()).append(": ").append(e.getValue()).append("\n");
        sb.append("======================================\n");
        return sb.toString();
    }
}