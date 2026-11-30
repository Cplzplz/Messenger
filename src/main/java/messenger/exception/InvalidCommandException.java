package messenger.exception;

public class InvalidCommandException extends RuntimeException {
    public InvalidCommandException(String command) {
        super("Unknown command: "+command);
    }
}