package projectbp2.model;

public class OrderDetail {
    private int orderDetailId;
    private int orderId;
    private int menuId;
    private int quantity;
    private double subtotal;

    // Constructor
    public OrderDetail(int orderDetailId, int orderId, int menuId, int quantity, double subtotal) {
        this.orderDetailId = orderDetailId;
        this.orderId = orderId;
        this.menuId = menuId;
        setQuantity(quantity);
        setSubtotal(subtotal);
    }

    // Getters
    public int getOrderDetailId() { return orderDetailId; }
    public int getOrderId() { return orderId; }
    public int getMenuId() { return menuId; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return subtotal; }

    // Setters with validation
    public void setOrderDetailId(int orderDetailId) { this.orderDetailId = orderDetailId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setMenuId(int menuId) { this.menuId = menuId; }
    
    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity harus positif");
        this.quantity = quantity;
    }
    
    public void setSubtotal(double subtotal) {
        if (subtotal < 0) throw new IllegalArgumentException("Subtotal tidak valid");
        this.subtotal = subtotal;
    }
}