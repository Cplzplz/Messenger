package messenger.server;

import messenger.exception.InvalidCommandException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommandParserTest {
    private final CommandParser parser=new CommandParser();


    @Test
    void testAllCommands() {
        // Test valid commands
    }

    @Test
    void testLowercaseLogin() throws InvalidCommandException{
        Command command=parser.parse("login sandro 1234");
        assertEquals("LOGIN",command.getName());
        assertEquals(List.of("sandro","1234"),command.getArgs());
    }

    @Test
    void testMessageKeepsSpaces() throws InvalidCommandException{
        Command command=parser.parse("MSG   wanna play games?  ");
        assertEquals(List.of("wanna play games?"),command.getArgs());
    }

    @Test
    void testEmptyLineThrowsException() {
        // Test empty input
    }

    @Test
    void testUnknownCommandThrowsException() {
        // Test unknown command
    }

    @Test
    void testWrongNumberOfArgumentsThrowsException() {
        // Test too few and too many arguments
    }
}
