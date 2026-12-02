package messenger.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatService {
    private Map<String,Recipient> online=new HashMap<>();


    public synchronized boolean addOnline(Recipient r){
        if(online.containsKey(r.getUsername())) return false;
        online.put(r.getUsername(),r);
        return true;
    }


    public synchronized void removeOnline(String username){
        online.remove(username);
    }


    public synchronized boolean isOnline(String username){
        return online.containsKey(username);
    }


    public synchronized void broadcastToRoom(String room,String line,String exceptUsername){
        for(Recipient r:online.values()){
            if(r.getCurrentRoom().equals(room)){
                if(exceptUsername==null || !r.getUsername().equals(exceptUsername)){
                    r.send(line);
                }
            }
        }
    }


    public synchronized boolean sendPrivate(String toUsername,String line){
        Recipient recipient=online.get(toUsername);
        if(recipient==null) {
            return false;
        }
        recipient.send(line);
        return true;
    }


    public synchronized int countInRoom(String room){
        int count=0;
        for(Recipient r:online.values()){
            if(r.getCurrentRoom().equals(room)){
                count++;
            }
        }
        return count;
    }


    public synchronized List<String> onlineUsers(){
        List<String> onlineUserList=new ArrayList<>();
        for(Recipient r:online.values()){
            onlineUserList.add(r.getUsername()+" ("+r.getCurrentRoom()+")");
        }
        onlineUserList.sort(String::compareToIgnoreCase);
        return onlineUserList;
    }
}
