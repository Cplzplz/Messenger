package messenger.server;

import messenger.exception.InvalidCommandException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CommandParserTest {
    private final CommandParser parser=new CommandParser();


    @Test
    void testAllCommands() throws InvalidCommandException{
        Command command;

        command=parser.parse("REGISTER luka 1234");
        assertEquals("REGISTER",command.getName());
        assertEquals(List.of("luka", "1234"),command.getArgs());

        command=parser.parse("LOGIN luka 1234");
        assertEquals("LOGIN",command.getName());
        assertEquals(List.of("luka", "1234"),command.getArgs());

        command=parser.parse("MSG hello everyone");
        assertEquals("MSG",command.getName());
        assertEquals(List.of("hello everyone"),command.getArgs());

        command=parser.parse("HISTORY");
        assertEquals("HISTORY",command.getName());
        assertEquals(List.of(),command.getArgs());

        command=parser.parse("USERS");
        assertEquals("USERS",command.getName());
        assertEquals(List.of(),command.getArgs());

        command=parser.parse("QUIT");
        assertEquals("QUIT",command.getName());
        assertEquals(List.of(),command.getArgs());

        command=parser.parse("JOIN games");
        assertEquals("JOIN",command.getName());
        assertEquals(List.of("games"),command.getArgs());

        command=parser.parse("ROOMS");
        assertEquals("ROOMS",command.getName());
        assertEquals(List.of(),command.getArgs());

        command=parser.parse("W nino hello there");
        assertEquals("W",command.getName());
        assertEquals(List.of("nino","hello there"),command.getArgs());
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
        command=parser.parse("W saba wanna play games?");
        assertEquals("saba",command.getArg(0));
        assertEquals("wanna play games?",command.getArg(1));
    }


    @Test
    void testEmptyLineThrowsException() {
        assertThrows(InvalidCommandException.class, () -> {
            parser.parse("");
        });
    }


    @Test
    void testUnknownCommandThrowsException() {
        assertThrows(InvalidCommandException.class, () -> {
            parser.parse("SOMETHING ");
        });
    }


    @Test
    void testWrongNumberOfArgumentsThrowsException() {
        assertThrows(InvalidCommandException.class, () -> {
            parser.parse("JOIN random lobby ");
        });
        assertThrows(InvalidCommandException.class, () -> {
            parser.parse("JOIN");
        });
    }
}