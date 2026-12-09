package messenger.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        Socket socket=null;
        try{
            socket=new Socket("localhost",5000);
            BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out=new PrintWriter(socket.getOutputStream(),true);
            BufferedReader keyboard=new BufferedReader(new InputStreamReader(System.in));
            ServerListener listener=new ServerListener(in);
            Thread thread=new Thread(listener);
            thread.start();
            String line;
            while((line=keyboard.readLine())!=null){
                out.println(line);
                if(line.trim().equalsIgnoreCase("QUIT")){
                    break;
                }
            }
        }catch(IOException e){
            System.out.println("Could not connect to the server or connection was interrupted.");
        }finally{
            if(socket!=null) {
                try{
                    socket.close();
                }catch (IOException e){
                    System.out.println("Could not close the connection.");
                }
            }
        }
    }
}
