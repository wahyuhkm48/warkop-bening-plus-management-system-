package projectbp2.service;

import projectbp2.dao.PaymentDAO;
import projectbp2.model.Payment;
import projectbp2.model.Order;
import projectbp2.dao.OrderDAO;
import java.sql.SQLException;
import java.sql.Timestamp;


public class PaymentService {
    private final PaymentDAO paymentDAO;
    private final OrderDAO orderDAO;

    public PaymentService(PaymentDAO paymentDAO, OrderDAO orderDAO) {
        this.paymentDAO = paymentDAO;
        this.orderDAO = orderDAO;
    }

     public Payment processPayment(int orderId, Payment.Method method, double amount) {
        try {
            // 1. Cek apakah order sudah dibayar
            if (paymentDAO.isPaymentExists(orderId)) {
                throw new IllegalStateException("Order sudah dibayar!");
            }

            // 2. Get order total
            Order order = orderDAO.getOrderById(orderId);
            if (order == null) {
                throw new IllegalArgumentException("Order tidak ditemukan!");
            }

            // 3. Validasi amount
            Payment payment = new Payment(orderId, method, amount);
            if (!payment.isAmountValid(order.getTotalPrice())) {
                throw new IllegalArgumentException(
                    method == Payment.Method.CASH ? 
                    "Jumlah pembayaran kurang!" : 
                    "Jumlah harus sama dengan total order!"
                );
            }

            // 4. Simpan payment
            if (!paymentDAO.createPayment(payment)) {
                throw new RuntimeException("Gagal menyimpan pembayaran");
            }

            return payment;
        } catch (SQLException e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public boolean updatePaymentStatus(int paymentId, Payment.Status status) {
        try {
            return paymentDAO.updatePaymentStatus(paymentId, status);
        } catch (SQLException e) {
            System.err.println("Error updating payment status: " + e.getMessage());
            return false;
        }
    }

    public Payment getPaymentByOrderId(int orderId) {
        try {
            return paymentDAO.getPaymentByOrderId(orderId);
        } catch (SQLException e) {
            System.err.println("Error getting payment: " + e.getMessage());
            return null;
        }
    }
}