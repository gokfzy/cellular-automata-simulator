package io.github.gokfzy.run;

import io.github.gokfzy.core.Memory;
import io.github.gokfzy.core.cell.attribute.Data;

public abstract class Run<D extends Data<D>> {

    protected Memory<D> memory;

    public Run(Memory<D> memory) { this.memory = memory; }
    public final void setMemory(Memory<D> memory) { this.memory = memory; }
    public final Memory<D> getMemory() { return this.memory; }

    public abstract void update();
}