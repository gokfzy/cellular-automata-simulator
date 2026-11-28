package io.github.gokfzy.example.lifegame;

import io.github.gokfzy.core.cell.attribute.Data;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public record lifeGameData(boolean isSurvival) implements Data<lifeGameData> {

    public static lifeGameData of(boolean isSurvival) { return new lifeGameData(isSurvival); }

    @Override
    public @NotNull lifeGameData empty() { return new lifeGameData(false); }

    @Override
    public Color getColor() { return isSurvival ? Color.BLACK : Color.WHITE; }
    @Override
    public lifeGameData nextData() { return lifeGameData.of(!isSurvival); }
    @Override
    public boolean equals(Object obj) { return obj instanceof lifeGameData && ((lifeGameData) obj).isSurvival == isSurvival; }
}
