package projectbp2.model;

import java.sql.Timestamp;

public class Payment {
    public enum Method { 
        CASH("cash"), 
        E_WALLET("e_wallet");

        private final String dbValue;
        Method(String dbValue) { this.dbValue = dbValue; }
        public String getDbValue() { return dbValue; }
    }

    public enum Status { 
        PENDING("pending"), 
        COMPLETED("completed"), 
        FAILED("failed");

        private final String dbValue;
        Status(String dbValue) { this.dbValue = dbValue; }
        public String getDbValue() { return dbValue; }
    }

    private int paymentId;
    private int orderId;
    private Method paymentMethod;
    private double paymentAmount;
    private Timestamp paymentDate;
    private Status status;
    private String paymentReference;

    // Constructor
    public Payment(int orderId, Method paymentMethod, double paymentAmount) {
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        setPaymentAmount(paymentAmount);
        this.paymentDate = new Timestamp(System.currentTimeMillis());
        this.status = Status.PENDING;
        this.paymentReference = "PAY-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }
    
    // Validasi jumlah pembayaran vs total order
    public boolean isAmountValid(double orderTotal) {
        if (this.paymentMethod == Method.CASH) {
            return this.paymentAmount >= orderTotal; // Cash boleh lebih
        }
        return this.paymentAmount == orderTotal; // E-Wallet harus exact
    }

    // Getters
    public int getPaymentId() { return paymentId; }
    public int getOrderId() { return orderId; }
    public Method getPaymentMethod() { return paymentMethod; }
    public double getPaymentAmount() { return paymentAmount; }
    public Timestamp getPaymentDate() { return paymentDate; }
    public Status getStatus() { return status; }
    public String getPaymentReference() { return paymentReference; }

    // Setters with validation
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setPaymentMethod(Method paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public void setPaymentAmount(double paymentAmount) {
        if (paymentAmount <= 0) throw new IllegalArgumentException("Jumlah pembayaran harus positif");
        this.paymentAmount = paymentAmount;
    }
    
    public void setPaymentDate(Timestamp paymentDate) {
        if (paymentDate == null) {
            throw new IllegalArgumentException("Payment date cannot be null");
        }
        this.paymentDate = paymentDate;
    }
    
    public void setStatus(Status status) {
        if (status == null) throw new IllegalArgumentException("Status tidak boleh null");
        this.status = status;
    }
    
    public void setPaymentReference(String paymentReference) {
        if (paymentReference == null || paymentReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment reference tidak boleh kosong");
        }
        this.paymentReference = paymentReference;
    }
}