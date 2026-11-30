package edu.sjsu.team10.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import edu.sjsu.team10.model.User;

public class UserDAO {

    public User findUser(String email, String password) {
    	
    	// sql query for finding login credential in db
    	String sql = "SELECT user_id, name, email, status FROM users " + "WHERE email = ? AND password = ?";


        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con = DBConnection.getConnection();
                    PreparedStatement preparedStatement =
                        con.prepareStatement(sql)) {
            	
            	// replace ? placeholder with actual email and password
                preparedStatement.setString(1, email);
                preparedStatement.setString(2, password);

                try (ResultSet rs = preparedStatement.executeQuery()) {
                	// if credential match 1 instance in users table then return their id, name and email
                    if (rs.next()) {
                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                rs.getString("status")
                            );
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
    
    public static boolean isConsumer(int userId) {

        String sql =
            "SELECT 1 "
          + "FROM consumer "
          + "WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement preparedStatement =
                 con.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isAdmin(int userId) {
        return existsIn("SELECT 1 FROM admin WHERE user_id = ?", userId);
    }

    public boolean isRestocker(int userId) {
        return existsIn("SELECT 1 FROM restocker WHERE user_id = ?", userId);
    }

    // a restocker can only log in after an admin has approved them (approved_by is set)
    public boolean isApprovedRestocker(int userId) {
        return existsIn("SELECT 1 FROM restocker WHERE user_id = ? AND approved_by IS NOT NULL", userId);
    }

    private boolean existsIn(String sql, int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ---------------------------------------------------------------
    // Sign-up. Each creates the users row plus its ISA subclass row in one
    // transaction. A duplicate email throws
    // SQLIntegrityConstraintViolationException.
    // ---------------------------------------------------------------

    // consumers are active right away
    public void createConsumer(String name, String email, String password) throws SQLException {
        createAccount(name, email, password, "INSERT INTO consumer (user_id) VALUES (?)");
    }

    // restockers start with approved_by = NULL, so they wait for an admin (Approve relationship)
    public void createRestocker(String name, String email, String password, String companyName)
            throws SQLException {
        createAccount(name, email, password,
            "INSERT INTO restocker (user_id, company_name) VALUES (?, ?)", companyName);
    }

    // A chef joins an existing restaurant (Work at) by entering its join code.
    // Returns false, creating nothing, if no restaurant has that code.
    public boolean createChef(String name, String email, String password, String joinCode)
            throws SQLException {
        return createAccount(name, email, password,
            "INSERT INTO chef (user_id, restaurant_id) "
          + "SELECT ?, restaurant_id FROM restaurant WHERE join_code = ?", joinCode);
    }

    // Inserts the users row, then runs roleSql with (new user_id, roleParams...).
    // If roleSql inserts nothing, everything is rolled back and false is returned.
    private boolean createAccount(String name, String email, String password,
                                  String roleSql, Object... roleParams) throws SQLException {

        String userSql =
            "INSERT INTO users (name, email, password, status) VALUES (?, ?, ?, 'active')";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement ps = con.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, password);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not retrieve generated user ID.");
                        }
                        userId = keys.getInt(1);
                    }
                }

                int inserted;
                try (PreparedStatement ps = con.prepareStatement(roleSql)) {
                    ps.setInt(1, userId);
                    for (int i = 0; i < roleParams.length; i++) {
                        ps.setObject(i + 2, roleParams[i]);
                    }
                    inserted = ps.executeUpdate();
                }
                if (inserted != 1) {
                    con.rollback();
                    return false;
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // returns false if the current password is wrong
    public boolean changePassword(int userId, String currentPassword, String newPassword)
            throws SQLException {

        String sql = "UPDATE users SET password = ? WHERE user_id = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            ps.setString(3, currentPassword);
            return ps.executeUpdate() == 1;
        }
    }
}
