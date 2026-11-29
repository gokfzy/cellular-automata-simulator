package io.github.gokfzy.core.run;

import io.github.gokfzy.core.Memory;
import io.github.gokfzy.core.cell.attribute.Data;

/**
 * Run the cellular automaton.
 * @param <D> Classes that implement Data should be consistent with the other "&lt;D&gt;".
 */
public abstract class Run<D extends Data<D>> {

    protected Memory<D> memory;

    /**
     * Creates a new <code>Run</code>.
     * @param memory <code>Memory</code> instance associated with it.
     */
    public Run(Memory<D> memory) { this.memory = memory; }

    /**
     * Sets up a <code>Memory</code> instance for <code>Run</code>.
     * @param memory A <code>Memory</code>
     */
    public final void setMemory(Memory<D> memory) { this.memory = memory; }

    /**
     * Retrieves the Memory instance associated with this Run instance.
     * @return the <code>Memory</code>.
     */
    public final Memory<D> getMemory() { return this.memory; }

    /**
     * Updates the <code>Memory</code>.
     */
    public abstract void update();
}