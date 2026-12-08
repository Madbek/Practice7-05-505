package ru.gr0550x.lec6.application;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandHistory {
    private final Deque<Command> history = new ArrayDeque<>();

    public void execute(Command command) {
        if (command.canExecute()) {
            command.execute();
            history.push(command);
        }
    }
    
    public boolean canUndo() {
        return !history.isEmpty();
    }

    public boolean undo() {
        if (!canUndo()) return false;

        history.pop().undo();
        return true;
    }
}
