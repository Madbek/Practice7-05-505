package ru.gr0550x.lec6.application;

public interface Command {
    void execute();
    void undo();
    boolean canExecute();
}
