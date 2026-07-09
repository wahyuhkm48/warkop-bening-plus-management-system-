package projectbp2.dao;

import projectbp2.model.Order;
import projectbp2.model.OrderDetail;
import projectbp2.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    // CREATE
    public int createOrder(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO orders (user_id, total_price, status, order_date) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, order.getUserId());
            stmt.setDouble(2, order.getTotalPrice());
            stmt.setString(3, order.getStatus().getDbValue());
            stmt.setTimestamp(4, order.getOrderDate());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1); // Return generated order_id
                }
            }
        }
        throw new SQLException("Failed to create order, no ID obtained");
    }

    public boolean createOrderDetail(Connection conn, OrderDetail detail) throws SQLException {
        String sql = "INSERT INTO order_details (order_id, menu_id, quantity, subtotal) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, detail.getOrderId());
            stmt.setInt(2, detail.getMenuId());
            stmt.setInt(3, detail.getQuantity());
            stmt.setDouble(4, detail.getSubtotal());
            
            return stmt.executeUpdate() > 0;
        }
    }

    // READ
    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToOrder(rs, conn);
                }
            }
        }
        return null;
    }

    public List<Order> getOrdersByUserId(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs, conn));
                }
            }
        }
        return orders;
    }

    // Helper Methods
    private Order mapResultSetToOrder(ResultSet rs, Connection conn) throws SQLException {
        return new Order(
            rs.getInt("order_id"),
            rs.getInt("user_id"),
            rs.getDouble("total_price"),
            Order.Status.valueOf(rs.getString("status").toUpperCase()),
            rs.getTimestamp("order_date"),
            getOrderDetails(conn, rs.getInt("order_id"))
        );
    }

    private List<OrderDetail> getOrderDetails(Connection conn, int orderId) throws SQLException {
        List<OrderDetail> details = new ArrayList<>();
        String sql = "SELECT * FROM order_details WHERE order_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    details.add(new OrderDetail(
                        rs.getInt("order_detail_id"),
                        rs.getInt("order_id"),
                        rs.getInt("menu_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("subtotal")
                    ));
                }
            }
        }
        return details;
    }
}