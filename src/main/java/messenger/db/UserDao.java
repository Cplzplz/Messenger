package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.User;

import java.sql.*;
import java.time.LocalDateTime;

public class UserDao {
    private final Database db;


    public UserDao(Database db){
        this.db=db;
    }


    public User register(String username,String password) throws SQLException, UsernameTakenException {
        String sql="INSERT INTO users (username,password) VALUES (?,?)";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setString(1,username);
            statement.setString(2,password);
            statement.executeUpdate();

            try(ResultSet resultSet=statement.getGeneratedKeys()){
                if(resultSet.next()){
                    int id=resultSet.getInt(1);
                    return new User(id,username,password,LocalDateTime.now());
                }
            }
        }
        catch (SQLIntegrityConstraintViolationException e) {
            throw new UsernameTakenException(username);
        }
        throw new SQLException("Could not retrieve generated user ID");
    }


    public User findByUsername(String username) throws SQLException{
        String sql="SELECT * FROM users WHERE username=?";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setString(1,username);

            try(ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    int userId=resultSet.getInt("id");
                    String userName=resultSet.getString("username");
                    String userPassword=resultSet.getString("password");
                    LocalDateTime userCreatedAt=resultSet.getTimestamp("created_at").toLocalDateTime();
                    return new User(userId,userName,userPassword,userCreatedAt);
                }
            }
        }
        return null;
    }


    public User findById(int id) throws SQLException{
        String sql="SELECT * FROM users WHERE id=?";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setInt(1,id);

            try(ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    int userId=resultSet.getInt("id");
                    String userName=resultSet.getString("username");
                    String userPassword=resultSet.getString("password");
                    LocalDateTime userCreatedAt=resultSet.getTimestamp("created_at").toLocalDateTime();
                    return new User(userId,userName,userPassword,userCreatedAt);
                }
            }
        }
        return null;
    }


    public User checkLogin(String username,String password) throws SQLException{
        String sql="SELECT * FROM users WHERE username=? AND password=?";
        try(Connection connection= db.getConnection();
            PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setString(1,username);
            statement.setString(2,password);

            try(ResultSet resultSet=statement.executeQuery()){
                if(resultSet.next()){
                    int userId=resultSet.getInt("id");
                    String userName=resultSet.getString("username");
                    String userPassword=resultSet.getString("password");
                    LocalDateTime userCreatedAt=resultSet.getTimestamp("created_at").toLocalDateTime();
                    return new User(userId,userName,userPassword,userCreatedAt);
                }
            }
        }
        return null;
    }
}