package messenger.server;

import messenger.db.Database;
import messenger.db.MessageDao;
import messenger.db.UserDao;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class ManyClientsTest {

    private static final int CLIENT_COUNT = 10;
    private static final int MESSAGES_PER_CLIENT = 100;
    private static final int EXPECTED_MESSAGES = 1000;


    @Test
    void testManyClients() throws Exception{
        Database db=new Database("jdbc:mysql://localhost:3306/messenger_test","root","raptor2000");
        UserDao users=new UserDao(db);
        MessageDao messages=new MessageDao(db);
        try(Connection connection=db.getConnection();
             Statement statement=connection.createStatement()){
            statement.executeUpdate("DELETE FROM messages");
            statement.executeUpdate("DELETE FROM users");
        }
        assertEquals(0, messages.count());


        ChatServer server=new ChatServer(5555, db);
        Thread serverThread=new Thread(()->{
            try {
                server.start();
            }catch (IOException e){
                throw new RuntimeException(e);
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
        waitForServer(5555);
        List<Socket> sockets=new ArrayList<>();
        List<PrintWriter> outputs=new ArrayList<>();
        List<AtomicInteger> receivedCounts=new ArrayList<>();
        ExecutorService senderPool=Executors.newFixedThreadPool(CLIENT_COUNT);


        try{
            String suffix=String.valueOf(System.currentTimeMillis());
            String[] usernames=new String[CLIENT_COUNT];
            String password="password123";
            for(int i=0;i<CLIENT_COUNT;i++){
                usernames[i]="many"+suffix+i;
                users.register(usernames[i],password);
            }


            CountDownLatch allReceived=new CountDownLatch(CLIENT_COUNT);
            for (int i=0;i<CLIENT_COUNT;i++){
                Socket socket = new Socket("localhost",5555);
                sockets.add(socket);
                BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true
                );
                outputs.add(out);


                out.println("LOGIN "+usernames[i]+" "+password);
                String response=in.readLine();
                assertNotNull(response);
                assertTrue(response.startsWith("SUCCESS"), response);


                AtomicInteger received=new AtomicInteger(0);
                receivedCounts.add(received);
                Thread readerThread=new Thread(new ClientReader(in,received,allReceived));

                readerThread.setDaemon(true);
                readerThread.start();
            }


            CountDownLatch ready=new CountDownLatch(CLIENT_COUNT);
            CountDownLatch start=new CountDownLatch(1);
            List<Future<?>> futures=new ArrayList<>();

            for(int i=0;i<CLIENT_COUNT;i++){
                final int clientNumber=i;
                final PrintWriter out=outputs.get(i);
                Future<?> future=senderPool.submit(()->{
                    ready.countDown();
                    try{
                        start.await();
                        for(int j=0;j<MESSAGES_PER_CLIENT;j++){
                            out.println("MSG client"+clientNumber+" message"+j);
                        }
                        if(out.checkError()){
                            throw new RuntimeException("Failed to send messages");
                        }
                    }catch(InterruptedException e){
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(e);
                    }
                });
                futures.add(future);
            }
            assertTrue(
                    ready.await(5,TimeUnit.SECONDS),
                    "Sending threads did not become ready"
            );
            long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(10);
            start.countDown();


            for(Future<?> future:futures){
                long remaining=deadline-System.nanoTime();
                assertTrue(remaining>0,"Sending took too long");
                future.get(remaining,TimeUnit.NANOSECONDS);
            }
            long remaining=deadline-System.nanoTime();
            assertTrue(remaining>0 && allReceived.await(remaining,TimeUnit.NANOSECONDS),"Not every client received 1000 messages within 10 seconds");
            assertEquals(EXPECTED_MESSAGES,messages.count());
            for (int i = 0; i < CLIENT_COUNT; i++) {
                assertEquals(EXPECTED_MESSAGES,receivedCounts.get(i).get(),"Client " +i+ " received the wrong number of messages");
            }
        }finally{
            for(Socket socket:sockets){
                try{
                    socket.close();
                } catch (IOException ignored){
                }
            }
            senderPool.shutdownNow();
            server.stop();
        }
    }
    private void waitForServer(int port) throws Exception{
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(System.nanoTime()<deadline){
            try(Socket socket=new Socket("localhost",port)){
                return;
            }catch(IOException e){
                Thread.sleep(50);
            }
        }
        fail("Server did not start");
    }
}