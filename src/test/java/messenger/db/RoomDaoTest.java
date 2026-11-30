package messenger.db;

import messenger.model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RoomDaoTest {
    private RoomDao roomDao;


    @BeforeEach
    void setUp(){
        Database db=new Database("jdbc:mysql://localhost:3306/messenger_test","root","raptor2000");
        roomDao=new RoomDao(db);
    }


    @Test
    void generalExists() throws Exception{
        Room testRoom=roomDao.findOrCreate("general");
        assertNotNull(testRoom);
        assertEquals("general",testRoom.getName());
    }


    @Test
    void findOrCreateTwiceCreatesOneRoom() throws Exception{
        Room testRoom1=roomDao.findOrCreate("test_room");
        Room testRoom2=roomDao.findOrCreate("test_room");

        assertNotNull(testRoom1);
        assertNotNull(testRoom2);

        assertEquals(testRoom1.getId(),testRoom2.getId());
    }


    @Test
    void findAllIsSorted() throws Exception{
        List<Room> testRooms=roomDao.findAll();
        assertNotNull(testRooms);
        assertFalse(testRooms.isEmpty());
        for(int i=0;i<testRooms.size()-1;i++){
            String testRoomName1=testRooms.get(i).getName();
            String testRoomName2=testRooms.get(i+1).getName();
            assertTrue(testRoomName1.compareTo(testRoomName2)<=0);
        }
    }
}