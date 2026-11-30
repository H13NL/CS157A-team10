package edu.sjsu.team10.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import edu.sjsu.team10.model.Restaurant;

public class RestaurantDAO {

    // Work at relationship: returns the one restaurant a chef belongs to,
    // or null if the user is not a chef
    public Restaurant findByChef(int userId) {

        String sql = "SELECT r.restaurant_id, r.restaurant_name "
                   + "FROM chef c JOIN restaurant r ON c.restaurant_id = r.restaurant_id "
                   + "WHERE c.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    return new Restaurant(
                            rs.getInt("restaurant_id"),
                            rs.getString("restaurant_name")
                        );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ---------------------------------------------------------------
    // Admin: restaurants and their join codes
    // ---------------------------------------------------------------

    // no 0/O or 1/I, so a code read aloud or copied by hand isn't mistyped
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    // every restaurant with its join code and how many chefs work there
    public List<Restaurant> findAll() throws SQLException {
        String sql = "SELECT r.restaurant_id, r.restaurant_name, r.join_code, COUNT(c.user_id) AS chefs "
                   + "FROM restaurant r LEFT JOIN chef c ON c.restaurant_id = r.restaurant_id "
                   + "GROUP BY r.restaurant_id, r.restaurant_name, r.join_code "
                   + "ORDER BY r.restaurant_name";

        List<Restaurant> restaurants = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                restaurants.add(new Restaurant(
                    rs.getInt("restaurant_id"),
                    rs.getString("restaurant_name"),
                    rs.getString("join_code"),
                    rs.getInt("chefs")
                ));
            }
        }
        return restaurants;
    }

    // Creates a restaurant with a fresh random join code.
    // Throws SQLIntegrityConstraintViolationException if the name is already taken.
    public int create(int adminId, String name) throws SQLException {
        String sql = "INSERT INTO restaurant (restaurant_name, join_code) VALUES (?, ?)";

        // a code collision is very unlikely, but retry a few times rather than fail
        for (int attempt = 0; ; attempt++) {
            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);
                try {
                    int restaurantId;
                    try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, name);
                        ps.setString(2, newJoinCode());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            restaurantId = keys.getInt(1);
                        }
                    }
                    con.commit();
                    return restaurantId;
                } catch (SQLException e) {
                    con.rollback();
                    if (!(e instanceof SQLIntegrityConstraintViolationException)
                            || nameTaken(con, name) || attempt >= 4) {
                        throw e;
                    }
                    // otherwise it was the join code that collided: try another
                }
            }
        }
    }

    private boolean nameTaken(Connection con, String name) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM restaurant WHERE restaurant_name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String newJoinCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return code.toString();
    }
}
