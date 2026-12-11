package hotelhub.service;

import hotelhub.model.DomainException;
import java.util.ArrayDeque;
import java.util.Deque;

public final class CommandHistory {
    private final Deque<Command> executed = new ArrayDeque<>();
    private final Deque<Command> undone = new ArrayDeque<>();
    private final AuditLog audit;

    public CommandHistory(AuditLog audit) { this.audit = audit; }

    public void execute(Command command) {
        command.execute();
        executed.push(command);
        undone.clear();
        audit.addEntry("EXECUTE " + command.description());
    }

    public void undo() {
        Command command = executed.peek();
        if (command == null) throw new DomainException("Nothing to undo.");
        command.undo();
        executed.pop();
        undone.push(command);
        audit.addEntry("UNDO " + command.description());
    }

    public void redo() {
        Command command = undone.peek();
        if (command == null) throw new DomainException("Nothing to redo.");
        command.execute();
        undone.pop();
        executed.push(command);
        audit.addEntry("REDO " + command.description());
    }
}
