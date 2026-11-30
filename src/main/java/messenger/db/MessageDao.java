package messenger.db;

import messenger.model.Message;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {
    private final Database db;


    public MessageDao(Database db){
        this.db=db;
    }


    public Message saveRoomMessage(int senderId, int roomId, String text) throws SQLException{
        String sql="INSERT INTO messages (sender_id,room_id,text) VALUES (?,?,?)";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setInt(1,senderId);
            statement.setInt(2,roomId);
            statement.setString(3,text);
            statement.executeUpdate();

            int id;

            try(ResultSet resultSet=statement.getGeneratedKeys()){
                if (resultSet.next()){
                    id=resultSet.getInt(1);
                }
                else{
                    throw new SQLException("Could not retrieve generated message ID");
                }
            }

            String selectSql="SELECT messages.*,users.username FROM messages JOIN users ON messages.sender_id=users.id WHERE messages.id=? ";

            try(PreparedStatement selectStatement=connection.prepareStatement(selectSql)){
                selectStatement.setInt(1,id);
                try(ResultSet resultSet=selectStatement.executeQuery()){
                    if(resultSet.next()){
                        String senderName=resultSet.getString("username");
                        LocalDateTime sentAt=resultSet.getTimestamp("sent_at").toLocalDateTime();
                        return new Message(id,senderId,senderName,roomId,null,text,sentAt);
                    }
                }
            }
        }
        throw new SQLException("Could not retrieve saved message");
    }


    public Message savePrivateMessage(int senderId,int receiverId,String text) throws SQLException{
        String sql="INSERT INTO messages (sender_id,receiver_id,text) VALUES (?,?,?)";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setInt(1,senderId);
            statement.setInt(2,receiverId);
            statement.setString(3,text);
            statement.executeUpdate();

            int id;

            try(ResultSet resultSet=statement.getGeneratedKeys()){
                if (resultSet.next()){
                    id=resultSet.getInt(1);
                }
                else{
                    throw new SQLException("Could not retrieve generated message ID");
                }
            }

            String selectSql="SELECT messages.*,users.username FROM messages JOIN users ON messages.sender_id=users.id WHERE messages.id=? ";

            try(PreparedStatement selectStatement=connection.prepareStatement(selectSql)){
                selectStatement.setInt(1,id);
                try(ResultSet resultSet=selectStatement.executeQuery()){
                    if(resultSet.next()){
                        String senderName=resultSet.getString("username");
                        LocalDateTime sentAt=resultSet.getTimestamp("sent_at").toLocalDateTime();
                        return new Message(id,senderId,senderName,null,receiverId,text,sentAt);
                    }
                }
            }
        }
        throw new SQLException("Could not retrieve saved message");
    }


    public Message findById(int id) throws SQLException {
        String sql = "SELECT messages.*,users.username FROM messages JOIN users ON messages.sender_id=users.id WHERE messages.id=?";
        try (Connection connection=db.getConnection();
             PreparedStatement statement=connection.prepareStatement(sql)){

            statement.setInt(1,id);

            try(ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    int messageId=resultSet.getInt("id");
                    int senderId=resultSet.getInt("sender_id");
                    String senderName=resultSet.getString("username");

                    int roomIdValue=resultSet.getInt("room_id");
                    Integer roomId=resultSet.wasNull() ? null : roomIdValue;

                    int receiverIdValue=resultSet.getInt("receiver_id");
                    Integer receiverId=resultSet.wasNull() ? null : receiverIdValue;

                    String text=resultSet.getString("text");
                    LocalDateTime sentAt=resultSet.getTimestamp("sent_at").toLocalDateTime();

                    return new Message(messageId,senderId,senderName,roomId,receiverId,text,sentAt);
                }
            }
        }
        return null;
    }


    public List<Message> findLastInRoom(int roomId, int limit) throws SQLException{
        String sql="SELECT messages.*,users.username FROM messages JOIN users ON messages.sender_id=users.id WHERE messages.id IN (SELECT id FROM messages WHERE room_id=? ORDER BY sent_at DESC, id DESC LIMIT ?) ORDER BY messages.sent_at ASC, messages.id ASC";
        List<Message> messages=new ArrayList<>();
        try(Connection connection=db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setInt(1,roomId);
            statement.setInt(2,limit);

            try(ResultSet resultSet=statement.executeQuery()){
                while(resultSet.next()){
                    int id=resultSet.getInt("id");
                    int senderId=resultSet.getInt("sender_id");
                    String senderName=resultSet.getString("username");

                    int roomIdValue=resultSet.getInt("room_id");
                    Integer messageRoomId=resultSet.wasNull() ? null : roomIdValue;

                    int receiverIdValue=resultSet.getInt("receiver_id");
                    Integer receiverId=resultSet.wasNull() ? null : receiverIdValue;

                    String text=resultSet.getString("text");
                    LocalDateTime sentAt=resultSet.getTimestamp("sent_at").toLocalDateTime();

                    messages.add(new Message(id,senderId,senderName,messageRoomId,receiverId,text,sentAt));
                }
            }
        }
        return messages;
    }


    public int count() throws SQLException{
        String sql="SELECT COUNT(*) FROM messages";
        try(Connection connection=db.getConnection();
            Statement statement=connection.createStatement();
            ResultSet resultSet=statement.executeQuery(sql)) {
            if(resultSet.next()){
                return resultSet.getInt(1);
            }
        }
        return 0;
    }
}