package projectbp2.service;

import projectbp2.util.DatabaseConnection;
import projectbp2.dao.MenuDAO;
import projectbp2.dao.OrderDAO;
import projectbp2.model.Order;
import projectbp2.model.OrderDetail;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO;
    private final MenuDAO menuDAO;

    public OrderService(OrderDAO orderDAO, MenuDAO menuDAO) {
        this.orderDAO = orderDAO;
        this.menuDAO = menuDAO;
    }

    public int createOrder(Order order) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Validate stock first
            for (OrderDetail detail : order.getOrderDetails()) {
                if (!menuDAO.isStockAvailable(detail.getMenuId(), detail.getQuantity())) {
                    throw new SQLException("Insufficient stock for menu ID: " + detail.getMenuId());
                }
            }

            // 2. Create order
            order.setOrderDate(Timestamp.from(Instant.now()));
            int orderId = orderDAO.createOrder(conn, order);
            if (orderId == -1) {
                throw new SQLException("Failed to create order");
            }

            // 3. Process order details
            for (OrderDetail detail : order.getOrderDetails()) {
                detail.setOrderId(orderId);
                if (!orderDAO.createOrderDetail(conn, detail)) {
                    throw new SQLException("Failed to create order detail");
                }
                
                // 4. Reduce stock
                if (!menuDAO.reduceStock(conn, detail.getMenuId(), detail.getQuantity())) {
                    throw new SQLException("Failed to reduce stock");
                }
            }

            conn.commit();
            return orderId;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    public Order getOrderById(int orderId) {
        try {
            return orderDAO.getOrderById(orderId);
        } catch (SQLException e) {
            System.err.println("Error getting order: " + e.getMessage());
            return null;
        }
    }

    public List<Order> getOrdersByUserId(int userId) {
        try {
            return orderDAO.getOrdersByUserId(userId);
        } catch (SQLException e) {
            System.err.println("Error getting user orders: " + e.getMessage());
            return List.of();
        }
    }
    
    public boolean updateOrderStatus(int orderId, Order.Status status) {
    try {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            var stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.getDbValue());
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        }
    } catch (SQLException e) {
        System.err.println("Error updating order status: " + e.getMessage());
        return false;
    }
}
}