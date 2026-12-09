package messenger.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientReader implements Runnable{
    private BufferedReader in;
    private AtomicInteger received;
    private CountDownLatch allReceived;

    public ClientReader(BufferedReader in, AtomicInteger received, CountDownLatch allReceived){
        this.in=in;
        this.received=received;
        this.allReceived=allReceived;
    }

    @Override
    public void run(){
        try{
            String line;
            while((line=in.readLine())!=null){
                if(line.startsWith("[general] ")){
                    int count=received.incrementAndGet();
                    if (count==1000){
                        allReceived.countDown();
                    }
                }
            }

        }catch (IOException e){
            System.out.println("Client reader disconnected.");
        }
    }
}
