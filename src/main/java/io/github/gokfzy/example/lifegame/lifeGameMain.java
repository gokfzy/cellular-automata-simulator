package io.github.gokfzy.example.lifegame;

import io.github.gokfzy.core.Memory;
import io.github.gokfzy.gui.Demo;
import io.github.gokfzy.run.Run;

public class lifeGameMain {
    public static void main(String[] args) {
        Run<lifeGameData> run = new lifeGameRun(new Memory<>(lifeGameData.of(false)));
        Demo<lifeGameData> demo = new Demo<>(run);
        demo.start();
    }
}