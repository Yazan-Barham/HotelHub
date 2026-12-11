package hotelhub.service;

public interface Command {
    void execute();
    void undo();
    String description();

}
