package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserDaoTest {
    private UserDao userDao;


    @BeforeEach
    void setUp(){
        Database db=new Database("jdbc:mysql://localhost:3306/messenger_test","root","raptor2000");
        userDao=new UserDao(db);
    }


    @Test
    void registerReturnsUserWithId() throws Exception{
        String testUsername="Test_"+System.currentTimeMillis();
        User testUser=userDao.register(testUsername,"pass12345");
        assertNotNull(testUser);
        assertTrue(testUser.getId()>0);
        assertEquals(testUsername,testUser.getUsername());
    }


    @Test
    void registerDuplicateUsernameThrowsException() throws Exception{
        String testUsername="Test_"+System.currentTimeMillis();
        User testUser=userDao.register(testUsername,"pass12345");
        assertThrows(
                UsernameTakenException.class,() -> userDao.register(testUsername,"pass678910")
        );
    }


    @Test
    void findByUsernameReturnsNullForUnknownUser() throws Exception{
        User testUser=userDao.findByUsername("Unknown_"+System.currentTimeMillis());
        assertNull(testUser);
    }


    @Test
    void checkLoginWithCorrectAndWrongPassword() throws Exception{
        User testUser=userDao.register("Test_"+System.currentTimeMillis(),"pass12345");
        User correctPass=userDao.checkLogin(testUser.getUsername(),testUser.getPassword());
        User wrongPass=userDao.checkLogin(testUser.getUsername(),testUser.getPassword());

        assertNotNull(correctPass);
        assertNull(wrongPass);
    }
}