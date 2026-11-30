package messenger.db;

import messenger.model.Room;

import java.util.List;
import java.util.ArrayList;
import java.sql.*;
import java.time.LocalDateTime;

public class RoomDao {
    private final Database db;


    public RoomDao(Database db){
        this.db=db;
    }


    public Room findByName(String name) throws SQLException {
        String sql="SELECT * FROM rooms WHERE name=?";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setString(1,name);

            try(ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    int roomId =resultSet.getInt("id");
                    String roomName =resultSet.getString("name");
                    LocalDateTime roomCreatedAt=resultSet.getTimestamp("created_at").toLocalDateTime();
                    return new Room(roomId,roomName,roomCreatedAt);
                }
            }
        }
        return null;
    }


    public Room create(String name) throws SQLException{
        String sql="INSERT INTO rooms (name) VALUES (?)";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setString(1,name);
            statement.executeUpdate();

            try(ResultSet resultSet=statement.getGeneratedKeys()){
                if(resultSet.next()){
                    int id=resultSet.getInt(1);
                    return new Room(id,name,LocalDateTime.now());
                }
            }
        }
        throw new SQLException("Could not retrieve generated room ID");
    }


    public Room findOrCreate(String name) throws SQLException{
        Room room=findByName(name);
        if(room!=null){
            return room;
        }
        return create(name);
    }


    public List<Room> findAll() throws SQLException{
        String sql="SELECT * FROM rooms ORDER BY name ASC";
        List<Room> rooms=new ArrayList<>();
        try(Connection connection= db.getConnection();
            Statement statement=connection.createStatement();
            ResultSet resultSet= statement.executeQuery(sql)){
            while(resultSet.next()){
                int id=resultSet.getInt("id");
                String name=resultSet.getString("name");
                LocalDateTime createdAt=resultSet.getTimestamp("created_at").toLocalDateTime();
                rooms.add(new Room(id, name, createdAt));
            }
        }
        return rooms;
    }
}