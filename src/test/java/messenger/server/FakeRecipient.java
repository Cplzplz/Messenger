package messenger.server;

import java.util.ArrayList;
import java.util.List;

public class FakeRecipient implements Recipient{
    private String username;
    private String currentRoom;
    private List<String> receivedMessages=new ArrayList<>();


    public FakeRecipient(String username, String currentRoom) {
        this.username = username;
        this.currentRoom = currentRoom;
    }


    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getCurrentRoom() {
        return currentRoom;
    }

    @Override
    public void send(String line) {
        receivedMessages.add(line);
    }

    public List<String> getReceivedMessages() {
        return receivedMessages;
    }
}
