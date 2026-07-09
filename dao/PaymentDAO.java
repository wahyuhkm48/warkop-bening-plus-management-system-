package projectbp2.dao;

import projectbp2.model.Payment;
import projectbp2.util.DatabaseConnection;
import java.sql.*;

public class PaymentDAO {
    
    // Cek apakah order sudah punya payment
    public boolean isPaymentExists(int orderId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM payments WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    // CREATE
    public boolean createPayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (order_id, payment_method, payment_amount, " +
                     "payment_date, status, payment_reference) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, payment.getOrderId());
            stmt.setString(2, payment.getPaymentMethod().getDbValue());
            stmt.setDouble(3, payment.getPaymentAmount());
            stmt.setTimestamp(4, payment.getPaymentDate());
            stmt.setString(5, payment.getStatus().getDbValue());
            stmt.setString(6, payment.getPaymentReference());
            
            return stmt.executeUpdate() > 0;
        }
    }

    // UPDATE
    public boolean updatePaymentStatus(int paymentId, Payment.Status status) throws SQLException {
        String sql = "UPDATE payments SET status = ? WHERE payment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.getDbValue());
            stmt.setInt(2, paymentId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    // READ Payment by Order ID
    public Payment getPaymentByOrderId(int orderId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Payment payment = new Payment(
                        rs.getInt("order_id"),
                        Payment.Method.valueOf(rs.getString("payment_method").toUpperCase()),
                        rs.getDouble("payment_amount")
                    );
                    payment.setPaymentId(rs.getInt("payment_id"));
                    payment.setStatus(Payment.Status.valueOf(rs.getString("status").toUpperCase()));
                    return payment;
                }
            }
        }
        return null;
    }
}