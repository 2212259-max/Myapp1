package pk.edu.zab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

import pk.edu.zab.model.UserModel;
import pk.edu.zab.util.DbUtil;

public class UserDAO {
    private Connection con;

    public UserDAO() {
        con = DbUtil.getConnection();
    }

    // Check if user exists for login
    public UserModel checkUser(String username, String password) {
        UserModel um = null;

        try {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                um = new UserModel();
                um.setId(rs.getInt("id"));  // Changed from "iduser" to "id"
                um.setUsername(rs.getString("username"));  // Changed from setUser to setUsername
                um.setPassword(rs.getString("password"));  // Changed from setPass to setPassword
                um.setEmail(rs.getString("email"));
                um.setFname(rs.getString("fname"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return um;
    }

    // Add a new user to DB
    public boolean addUser(UserModel user) {
        boolean success = false;

        try {
            String sql = "INSERT INTO users (username, password, email, fname) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setString(1, user.getUsername());  // Changed from getUser to getUsername
            ps.setString(2, user.getPassword());  // Changed from getPass to getPassword
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getFname());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                // get generated ID
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    user.setId(rs.getInt(1));  // Changed from setIduser to setId
                }
                success = true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return success;
    }

    // Add this method to your UserDAO class

    public List<UserModel> getAllUsers() {
        List<UserModel> userList = new ArrayList<>();

        try {
            String sql = "SELECT id, username, email, fname FROM users ORDER BY id";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                UserModel user = new UserModel();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFname(rs.getString("fname"));
                userList.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return userList;
    }

}