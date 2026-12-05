package messenger.server;

import messenger.db.MessageDao;
import messenger.db.RoomDao;
import messenger.db.UserDao;
import messenger.exception.InvalidCommandException;
import messenger.exception.UsernameTakenException;
import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.SQLException;
import java.util.List;

public class ClientHandler implements Runnable,Recipient{
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ChatService chat;
    private UserDao users;
    private RoomDao rooms;
    private MessageDao messages;
    private User user;
    private Room currentRoom;
    private CommandParser parser;

    ClientHandler(Socket socket,ChatService chat,UserDao users,RoomDao rooms,MessageDao messages) throws IOException{
        this.socket=socket;
        this.chat=chat;
        this.users=users;
        this.rooms=rooms;
        this.messages=messages;
        this.in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out=new PrintWriter(socket.getOutputStream(),true);
        this.user=null;
        this.currentRoom=null;
        this.parser=new CommandParser();
    }

    @Override
    public void run() {
        try {
            String line;
            while((line=in.readLine()) != null){
                if(line.trim().isEmpty()){
                    continue;
                }
                try {
                    Command command=parser.parse(line);
                    switch (command.getName()) {
                        case "LOGIN":
                            handleLogin(command);
                            break;

                        case "REGISTER":
                            handleRegister(command);
                            break;

                        case "MSG":
                            handleMsg(command);
                            break;

                        case "HISTORY":
                            handleHistory(command);
                            break;

                        case "USERS":
                            handleUsers();
                            break;

                        case "JOIN":
                            handleJoin(command);
                            break;

                        case "ROOMS":
                            handleRooms(command);
                            break;

                        case "W":
                            handleWhisper(command);
                            break;

                        case "QUIT":
                            handleQuit();
                            return;
                    }
                } catch (InvalidCommandException e){
                    send("ERROR "+e.getMessage());

                } catch (SQLException e){
                    send("ERROR Database error");
                }
            }
        }catch(IOException e){
            System.out.println("Client disconnected: "+e.getMessage());
        }finally{
            logout();
            try{
                socket.close();
            }catch(IOException e){
                System.out.println("Error closing socket: "+ e.getMessage());
            }
        }
    }

    @Override
    public void send(String line){
        out.println(line);
    }

    @Override
    public String getUsername(){
        if(user==null){
            return null;
        }
        return user.getUsername();
    }


    @Override
    public String getCurrentRoom(){
        if(currentRoom==null){
            return null;
        }
        return currentRoom.getName();
    }


    private void handleRegister(Command c) throws SQLException{
        String username=c.getArg(0);
        String password=c.getArg(1);
        try{
            users.register(username,password);
            send("SUCCESS register successfully");
        }catch(UsernameTakenException e){
            send("ERROR "+e.getMessage());
        }
    }

    private void handleLogin(Command c) throws SQLException{
        if (user!=null) {
            send("ERROR You are already logged in");
            return;
        }
        String username=c.getArg(0);
        String password=c.getArg(1);
        User loggedUser= users.checkLogin(username,password);
        if(loggedUser==null){
            send("ERROR Invalid username or password");
            return;
        }
        user=loggedUser;
        currentRoom=rooms.findByName("general");
        if(!chat.addOnline(this)){
            user=null;
            currentRoom=null;
            send("ERROR This user is already online");
            return;
        }
        send("SUCCESS Welcome "+user.getUsername());
        chat.broadcastToRoom(currentRoom.getName(),user.getUsername()+" joined the room",user.getUsername());
    }

    private void handleMsg(Command c) throws SQLException{
        if(user==null){
            send("ERROR You must log in first");
            return;
        }
        String text=c.getArg(0);
        Message message=messages.saveRoomMessage(user.getId(),currentRoom.getId(),text);
        String line="["+currentRoom.getName()+"] "+user.getUsername()+": "+message.getText();
        chat.broadcastToRoom(currentRoom.getName(),line,null);
    }

    private void handleHistory(Command c) throws SQLException{
        if(user==null){
            send("ERROR You must log in first");
            return;
        }
        List<Message> history=messages.findLastInRoom(currentRoom.getId(),20);
        if(history.isEmpty()){
            send("No messages in this room yet");
            return;
        }
        for(Message message:history){
            send("["+currentRoom.getName()+"] "+ message.getSenderName()+ ": "+message.getText());
        }
    }

    private void handleUsers(){
        if(user==null){
            send("ERROR You must log in first");
            return;
        }
        List<String> onlineUsers=chat.onlineUsers();
        if(onlineUsers.isEmpty()){
            send("No users online");
            return;
        }
        send("Online users:");
        for(String username:onlineUsers){
            send(username);
        }
    }

    private void handleQuit(){
        String username;
        if(user==null){
            username="";
        }else{
            username=user.getUsername();
        }
        send("SUCCESS Goodbye "+username);
    }

    private void handleJoin(Command c) throws SQLException{
        if(user==null){
            send("ERROR You must log in first");
            return;
        }
        String oldRoom=currentRoom.getName();
        String roomName=c.getArg(0);
        Room newRoom=rooms.findOrCreate(roomName);
        if(oldRoom.equals(newRoom.getName())){
            send("ERROR You are already in this room");
            return;
        }
        chat.broadcastToRoom(oldRoom,"INFO "+user.getUsername()+" left "+oldRoom,user.getUsername());
        currentRoom=newRoom;
        send("SUCCESS Joined room "+currentRoom.getName());
        chat.broadcastToRoom(currentRoom.getName(),"INFO "+user.getUsername()+" joined "+currentRoom.getName(),user.getUsername());
    }

    private void handleRooms(Command c) throws SQLException{
        if(user==null){
            send("ERROR You must log in first");
            return;
        }
        List<Room> roomList=rooms.findAll();
        if(roomList.isEmpty()){
            send("No rooms available");
            return;
        }
        send("Available rooms:");
        for(Room room:roomList){
            send(room.getName());
        }
    }

    private void handleWhisper(Command c) throws SQLException{
        if(user==null){
            send("ERROR You must log in first");
            return;
        }
        String recipientName=c.getArg(0);
        String whisperedMsg=c.getArg(1);
        User whisperedUser=users.findByUsername(recipientName);
        if(whisperedUser==null){
            send("ERROR could not find the user");
            return;
        }
        if(!chat.isOnline(recipientName)){
            send("ERROR user is not online");
            return;
        }
        messages.savePrivateMessage(user.getId(),whisperedUser.getId(),whisperedMsg);
        boolean sent=chat.sendPrivate(whisperedUser.getUsername(),user.getUsername()+": "+whisperedMsg);
        if(!sent){
            send("ERROR User is no longer online");
            return;
        }
        send("SUCCESS whispered message to user: "+whisperedUser.getUsername());
    }

    private void logout(){
        if(user==null){
            return;
        }
        String username=user.getUsername();
        String roomName=currentRoom.getName();
        chat.removeOnline(username);
        chat.broadcastToRoom(roomName,"INFO "+username+" left "+roomName,null);
        user=null;
        currentRoom=null;
    }
}