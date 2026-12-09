package messenger.server;

import messenger.db.Database;
import messenger.db.MessageDao;
import messenger.db.RoomDao;
import messenger.db.UserDao;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    private int port;
    private Database db;
    private ServerSocket serverSocket;


    public ChatServer(int port,Database db) {
        this.port=port;
        this.db=db;
    }


    public void start() throws IOException{
        UserDao userDao=new UserDao(db);
        RoomDao roomDao=new RoomDao(db);
        MessageDao messageDao=new MessageDao(db);

        ChatService chatService=new ChatService();
        serverSocket = new ServerSocket(port);
        System.out.println("Server started on port " + port);

        while(true){
            try{
                Socket socket=serverSocket.accept();
                ClientHandler client=new ClientHandler(socket,chatService,userDao,roomDao,messageDao);
                Thread thread=new Thread(client);
                thread.start();
            }catch (IOException e){
                if(serverSocket.isClosed()){
                    break;
                }
                throw e;
            }
        }
    }


    public void stop() throws IOException{
        if(serverSocket!=null && !serverSocket.isClosed()){
            serverSocket.close();
        }
    }


    public static void main(String[] args) throws IOException{
        Database mainDb=new Database("jdbc:mysql://localhost:3306/messenger","root","raptor2000");
        ChatServer chatServer=new ChatServer(5000,mainDb);
        chatServer.start();
    }
}
