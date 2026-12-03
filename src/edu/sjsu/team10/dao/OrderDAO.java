package edu.sjsu.team10.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import edu.sjsu.team10.model.OrderIngredient;
import edu.sjsu.team10.model.OrderSummary;
public class OrderDAO {

    // All shared ingredients are orderable. The pantry join lets the page label
    // which items the logged-in consumer already keeps and their current amount.
    public List<OrderIngredient> findOrderableIngredients(int consumerId)
            throws SQLException {

        String sql =
            "SELECT i.ing_id, i.name, i.unit, k.qty_avai, "
          + "       CASE WHEN k.ing_id IS NULL THEN FALSE ELSE TRUE END AS in_pantry "
          + "FROM ingredient i "
          + "LEFT JOIN keeps k ON k.ing_id = i.ing_id AND k.consumer_id = ? "
          + "ORDER BY i.name";

        List<OrderIngredient> ingredients = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, consumerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ingredients.add(new OrderIngredient(
                        rs.getInt("ing_id"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getBoolean("in_pantry"),
                        rs.getBigDecimal("qty_avai")
                    ));
                }
            }
        }
        return ingredients;
    }

    public List<OrderSummary> findActiveByConsumer(int consumerId)
            throws SQLException {
    	// find the order that the consumer placed and ongoing
        String sql =
            "SELECT o.order_id, o.status, o.created_at, COUNT(i.ing_id) AS item_count "
          + "FROM ogs_order o "
          + "LEFT JOIN includes i ON i.order_id = o.order_id "
          + "WHERE o.consumer_id = ? "
          + "AND o.status NOT IN ('completed', 'cancelled') "
          + "GROUP BY o.order_id, o.status, o.created_at "
          + "ORDER BY o.created_at DESC";

        List<OrderSummary> orders = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, consumerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(new OrderSummary(
                        rs.getInt("order_id"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at"),
                        rs.getInt("item_count")
                    ));
                }
            }
        }

        return orders;
    }
    
    public boolean cancel(int consumerId, int orderId)
            throws SQLException {

        String sql =
            "UPDATE ogs_order "
          + "SET status = 'cancelled' "
          + "WHERE order_id = ? "
          + "AND consumer_id = ? "
          + "AND status = 'pending'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, consumerId);

            return ps.executeUpdate() == 1;
        }
    }
    // Creates the order, its ingredient lines, and the resulting pantry increase
    // atomically so they can never get out of sync.
    public int create(int consumerId, Map<Integer, BigDecimal> items)
            throws SQLException {

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int orderId;
                String orderSql =
                    "INSERT INTO ogs_order (consumer_id, status) VALUES (?, 'pending')";
                try (PreparedStatement ps = con.prepareStatement(
                        orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, consumerId);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Order id was not generated");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                String itemSql =
                    "INSERT INTO includes (order_id, ing_id, qty_ordered) "
                  + "SELECT ?, ing_id, ? FROM ingredient WHERE ing_id = ?";

                try (PreparedStatement itemStatement = con.prepareStatement(itemSql);) {
                    for (Map.Entry<Integer, BigDecimal> item : items.entrySet()) {
                        itemStatement.setInt(1, orderId);
                        itemStatement.setBigDecimal(2, item.getValue());
                        itemStatement.setInt(3, item.getKey());
                        if (itemStatement.executeUpdate() != 1) {
                            throw new SQLException("An ordered ingredient was not found");
                        }
                    }
                }

                con.commit();
                return orderId;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // The connection is closing; preserve the original result.
                }
            }
        }
    }
}
