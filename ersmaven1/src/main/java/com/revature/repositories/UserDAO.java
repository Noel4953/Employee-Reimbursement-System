package com.revature.repositories;

import com.revature.models.Role;
import com.revature.models.User;
import com.revature.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.sql.SQLException;
import com.revature.util.Passwords;

public class UserDAO {
    private User currentUser;

    private User readUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        for (Role role : Role.values()) {
            if (role.toString().equalsIgnoreCase(rs.getString("role"))) user.setRole(role);
        }
        user.setAddress(rs.getString("address"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getLong("phone"));
        return user;
    }

    private Optional<User> find(String sql, Object key) {
        try (Connection conn = ConnectionFactory.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, key);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(readUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Account lookup failed");
        }
    }

    public Optional<User> getByUsername(String username) {
        return find("SELECT * FROM user_table WHERE username = ?", username);
    }

    public Optional<User> getByEmail(String email) {
        return find("SELECT * FROM user_table WHERE email = ?", email);
    }

    public Optional<User> getByUserId(int id) {
        return find("SELECT * FROM user_table WHERE id = ?", id);
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM user_table")) {
            while (rs.next()) users.add(readUser(rs));
            return users;
        } catch (SQLException e) {
            throw new IllegalStateException("Account listing failed");
        }
    }

    public User create(User input) {
        String hash = Passwords.hash(input.getPassword());
        input.setPassword(null);
        String sql = "INSERT INTO user_table (username,password,role) VALUES (?,?,?)";
        try (Connection conn = ConnectionFactory.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, input.getUsername());
            stmt.setString(2, hash);
            stmt.setString(3, input.getRole().toString());
            if (stmt.executeUpdate() != 1) return null;
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) return null;
                input.setId(keys.getInt(1));
                return input;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    public User login(String username, String password) {
        currentUser = null;
        if (username == null || !Passwords.valid(password)) return null;
        try (Connection conn = ConnectionFactory.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM user_table WHERE username = ?")) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && username.equals(rs.getString("username"))
                        && Passwords.matches(password, rs.getString("password"))) {
                    currentUser = readUser(rs);
                }
                return currentUser;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    public Optional<User> exampleRetrieveCurrentUser() {
        return Optional.ofNullable(currentUser);
    }
}
