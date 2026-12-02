package messenger.server;

import messenger.exception.InvalidCommandException;

import java.util.ArrayList;
import java.util.List;

public class CommandParser {
    public Command parse(String line) throws InvalidCommandException{
        if(line==null || line.trim().isEmpty()){
            throw new InvalidCommandException("Empty command");
        }

        String[] parts=line.trim().split("\\s+",2);

        String name=parts[0].toUpperCase();
        List<String> args=new ArrayList<>();
        String[] arguments;

        switch(name){
            case "REGISTER":
            case "LOGIN":
                if(parts.length<2){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                arguments=parts[1].trim().split("\\s+");
                if(arguments.length!=2){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                args.add(arguments[0]);
                args.add(arguments[1]);
                break;

            case "MSG":
                if(parts.length<2 || parts[1].trim().isEmpty()){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                args.add(parts[1].trim());
                break;

            case "W":
                if(parts.length<2){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                arguments=parts[1].trim().split("\\s+",2);
                if(arguments.length!=2 || arguments[1].trim().isEmpty()){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                args.add(arguments[0]);
                args.add(arguments[1].trim());
                break;

            case "JOIN":
                if(parts.length<2 || parts[1].trim().isEmpty()){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                arguments=parts[1].trim().split("\\s+");
                if(arguments.length!=1){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                args.add(arguments[0]);
                break;

            case "HISTORY":
            case "USERS":
            case "QUIT":
            case "ROOMS":
                if(parts.length!=1){
                    throw new InvalidCommandException("Wrong number of arguments");
                }
                break;

            default:
                throw new InvalidCommandException("Unknown command");
        }

        return new Command(name,args);
    }
}
