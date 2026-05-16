package behavioral;

// PATTERN: Command interface
public interface Command {
    void execute();
    void undo();
    String getDescription();
}
