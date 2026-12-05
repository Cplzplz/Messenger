package messenger.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChatServiceTest {
    private ChatService chat;

    @BeforeEach
    void setUp(){
        chat=new ChatService();
    }


    @Test
    void testAddOnlineTwice(){
        FakeRecipient recipient1=new FakeRecipient("Sandro","general");
        FakeRecipient recipient2=new FakeRecipient("Sandro","general");

        assertTrue(chat.addOnline(recipient1));
        assertFalse(chat.addOnline(recipient2));
    }


    @Test
    void broadcastToRoomReachesOnlyThatRoomAndSkipsExceptUsername(){
        FakeRecipient sandro=new FakeRecipient("Sandro","general");
        FakeRecipient saba=new FakeRecipient("Saba","general");
        FakeRecipient lazare=new FakeRecipient("Lazare","games");

        chat.addOnline(sandro);
        chat.addOnline(saba);
        chat.addOnline(lazare);

        chat.broadcastToRoom("general","Hello Hello Hello!","Sandro");

        assertTrue(sandro.getReceivedMessages().isEmpty());
        assertEquals(1,saba.getReceivedMessages().size());
        assertEquals("Hello everyone",saba.getReceivedMessages().get(0));
        assertTrue(saba.getReceivedMessages().isEmpty());
    }


    @Test
    void testSendPrivateOfflineUser(){
        boolean result=chat.sendPrivate("saba","Hello");
        assertFalse(result);
    }


    @Test
    void onlineUsersIsSortedAndReturnedListDoesNotChangeTheService(){
        FakeRecipient sandro=new FakeRecipient("Sandro","general");
        FakeRecipient saba=new FakeRecipient("Saba","general");
        FakeRecipient lazare=new FakeRecipient("Lazare","games");

        chat.addOnline(sandro);
        chat.addOnline(saba);
        chat.addOnline(lazare);

        List<String> onlineUsers=chat.onlineUsers();

        assertEquals(List.of("Lazare (games)", "Saba (general)", "Sandro (general)"),onlineUsers);
        onlineUsers.clear();
        assertEquals(3,chat.onlineUsers().size());
    }
}
