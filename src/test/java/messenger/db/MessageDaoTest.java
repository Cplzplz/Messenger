package messenger.db;

import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MessageDaoTest {
    private MessageDao messageDao;
    private UserDao userDao;
    private RoomDao roomDao;


    @BeforeEach
    void setUp(){
        Database db=new Database("jdbc:mysql://localhost:3306/messenger_test","root","raptor2000");
        messageDao=new MessageDao(db);
        userDao=new UserDao(db);
        roomDao=new RoomDao(db);
    }


    @Test
    void savedMessagesReturnCorrectInformation() throws Exception{
        String username1="sender_" +System.currentTimeMillis();
        String username2 ="receiver_"+System.currentTimeMillis();

        User sender=userDao.register(username1,"password123");
        User receiver=userDao.register(username2,"password123");

        Room room=roomDao.findOrCreate("test_room_"+System.currentTimeMillis());
        Message roomMessage=messageDao.saveRoomMessage(sender.getId(),room.getId(),"Hello room");
        Message privateMessage=messageDao.savePrivateMessage(sender.getId(),receiver.getId(),"Hello privately");

        assertNotNull(roomMessage);
        assertTrue(roomMessage.getId() > 0);
        assertEquals(username1, roomMessage.getSenderName());
        assertNotNull(roomMessage.getSendAt());

        assertNotNull(privateMessage);
        assertTrue(privateMessage.getId() > 0);
        assertEquals(username1, privateMessage.getSenderName());
        assertNotNull(privateMessage.getSendAt());
    }


    @Test
    void findLastInRoomReturnsNewest20OldestFirst() throws Exception{
        String username="sender_" +System.currentTimeMillis();
        User sender=userDao.register(username,"password123");

        Room testRoom=roomDao.findOrCreate("test_room_"+System.currentTimeMillis());

        for(int i=0;i<=21;i++){
            messageDao.saveRoomMessage(sender.getId(),testRoom.getId(),"Msg "+i);
        }

        List<Message> messages=messageDao.findLastInRoom(testRoom.getId(),21);

        assertNotNull(messages);
        assertFalse(messages.isEmpty());
        assertEquals(20,messages.size());

        int start=21-20+1;

        for(int i=0;i<messages.size();i++){
            assertEquals("Msg "+(start+i),messages.get(i).getText());
        }
    }


    @Test
    void messagesFromAnotherRoomAreNotIncluded() throws Exception{
        String username="sender_" +System.currentTimeMillis();
        User sender=userDao.register(username,"password123");


        Room testRoom1=roomDao.findOrCreate("test_room_"+System.currentTimeMillis());
        Room testRoom2=roomDao.findOrCreate("test_room_"+System.currentTimeMillis());

        messageDao.saveRoomMessage(sender.getId(),testRoom1.getId(),"Hello room 1");
        messageDao.saveRoomMessage(sender.getId(),testRoom2.getId(),"Hello room 2");

        List<Message> messages=messageDao.findLastInRoom(testRoom1.getId(),20);

        assertEquals(1,messages.size());
        assertEquals(testRoom1.getId(),messages.get(0).getRoomId());
        assertEquals("Hello room 1",messages.get(0).getText());
    }
}
