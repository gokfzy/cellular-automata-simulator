package io.github.gokfzy.core.cell.attribute;

import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.Objects;

/**
 *  Store the cell data.
 * @author Gokfzy
 * @since 1.0.0
 * @param <D> Classes that implement Data.
 */
public interface Data<D extends Data<D>> {
    /**
     * Define an empty cell. Memory will not store this.
     * @return Examples of empty cells.
     * @since 1.0.0
     */
    @NotNull D empty();

    /**
     * Returns a value indicating whether the cell is empty. This method does not usually need to be overridden.
     * @return <code>true</code> The cell is empty.
     *         <code>false</code>The cell is not empty.
     * @since 1.0.0
     */
    default boolean isEmpty() { return Objects.equals(this, empty()); }

    /**
     * Returns the colour of the displayed cell. If you are not using the demo, there is no need to override this method.
     * @return The colour of the displayed cell.
     * @since 1.0.0
     */
    default Color getColor() { return Color.white; }

    /**
     * Returns the next piece of data displayed when a cell is clicked. If you are not using the demo, there is no need to override it.
     * @return The next piece of data displayed when a cell is clicked.
     * @since 1.0.0
     */
    default D nextData() { return empty(); }
}