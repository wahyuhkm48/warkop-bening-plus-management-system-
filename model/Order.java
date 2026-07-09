package projectbp2.model;

import java.sql.Timestamp;
import java.util.List;

public class Order {
    public enum Status { 
        PENDING("pending"), 
        COMPLETED("completed"), 
        CANCELED("canceled");

        private final String dbValue;
        Status(String dbValue) { this.dbValue = dbValue; }
        public String getDbValue() { return dbValue; }
    }

    private int orderId;
    private int userId;
    private double totalPrice;
    private Status status;
    private Timestamp orderDate;
    private List<OrderDetail> orderDetails;

    // Constructor
    public Order(int orderId, int userId, double totalPrice, Status status, 
                Timestamp orderDate, List<OrderDetail> orderDetails) {
        this.orderId = orderId;
        this.userId = userId;
        setTotalPrice(totalPrice);
        this.status = status;
        this.orderDate = orderDate;
        this.orderDetails = orderDetails;
    }

    // Getters
    public int getOrderId() { return orderId; }
    public int getUserId() { return userId; }
    public double getTotalPrice() { return totalPrice; }
    public Status getStatus() { return status; }
    public Timestamp getOrderDate() { return orderDate; }
    public List<OrderDetail> getOrderDetails() { return orderDetails; }

    // Setters with validation
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public void setTotalPrice(double totalPrice) {
        if (totalPrice < 0) throw new IllegalArgumentException("Total harga tidak valid");
        this.totalPrice = totalPrice;
    }
    
    public void setStatus(Status status) { this.status = status; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }

    public void addOrderDetail(OrderDetail detail) {
        this.orderDetails.add(detail);
        this.totalPrice += detail.getSubtotal();
    }
}