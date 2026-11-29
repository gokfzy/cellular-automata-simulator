package io.github.gokfzy.core.cell;

import io.github.gokfzy.core.cell.attribute.Data;
import io.github.gokfzy.core.cell.attribute.Pos;

/**
 * Cells in memory.
 * @param pos A <code>Pos</code>.
 * @param data A <code>Data</code>.
 * @param <D> Classes that implement Data should be consistent with the other "&lt;D&gt;".
 * @author Gokfzy
 * @since 1.0.0
 */
public record Cell<D extends Data<D>>(Pos pos, D data) {
    /**
     * Returns a new Cell object.
     * @since 1.0.0
     * @param pos A <code>Pos</code>.
     * @param data A <code>Data</code>.
     * @param <D> Classes that implement Data should be consistent with the other "&lt;D&gt;".
     * @return A new Cell object.
     */
    public static <D extends Data<D>> Cell<D> of(Pos pos, D data) { return new Cell<>(pos, data); }
}
