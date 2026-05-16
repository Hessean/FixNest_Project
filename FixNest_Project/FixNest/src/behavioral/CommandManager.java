package behavioral;

import java.util.Stack;

public class CommandManager {
    private Stack<Command> history = new Stack<>();

    public void executeCommand(Command cmd) {
        cmd.execute();
        history.push(cmd);
    }

    public boolean undoLast() {
        if (!history.isEmpty()) {
            Command cmd = history.pop();
            cmd.undo();
            return true;
        }
        return false;
    }

    public boolean canUndo() { return !history.isEmpty(); }

    public String getLastCommandDescription() {
        if (!history.isEmpty()) return history.peek().getDescription();
        return "Nothing to undo";
    }
}
