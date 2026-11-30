package messenger.model;

import java.time.LocalDateTime;

public class Message {
    private int id;
    private int senderId;
    private String senderName;
    private Integer roomId;
    private Integer receiverId;
    private String text;
    private LocalDateTime sendAt;


    public Message(int id, int senderId, String senderName, Integer roomId, Integer receiverId, String text, LocalDateTime sendAt) {
        this.id = id;
        this.senderId = senderId;
        this.senderName = senderName;
        this.roomId = roomId;
        this.receiverId = receiverId;
        this.text = text;
        this.sendAt = sendAt;
    }


    public int getId() {
        return id;
    }

    public int getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getSendAt() {
        return sendAt;
    }


    public boolean isPrivate(){
        return receiverId!=null;
    }


    public String format(){
        StringBuilder result=new StringBuilder();
        result.append("[");
        result.append(getSendAt());
        result.append("] ");
        result.append(getSenderName());
        result.append(": ");
        result.append(getText());
        return result.toString();
    }
}