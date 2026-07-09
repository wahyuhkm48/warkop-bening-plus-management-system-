package projectbp2.model;

public class Menu {
    public enum Category { 
        SIGNATURE("signature"), 
        NON_SIGNATURE("non_signature"), 
        JUS("jus"), 
        MAIN_COURSE("main_course"), 
        SNACK("snack");

        private final String dbValue;
        Category(String dbValue) { this.dbValue = dbValue; }
        public String getDbValue() { return dbValue; }
    }

    public enum Type { 
        HOT("hot"), 
        ICE("ice"), 
        NONE("none");

        private final String dbValue;
        Type(String dbValue) { this.dbValue = dbValue; }
        public String getDbValue() { return dbValue; }
    }

    private int menuId;
    private String menuName;
    private Category category;
    private Type type;
    private int stock;
    private double price;

    // Constructor
    public Menu(int menuId, String menuName, Category category, Type type, int stock, double price) {
        this.menuId = menuId;
        this.menuName = menuName;
        this.category = category;
        this.type = type;
        setStock(stock);
        setPrice(price);
    }

    // Getters
    public int getMenuId() { return menuId; }
    public String getMenuName() { return menuName; }
    public Category getCategory() { return category; }
    public Type getType() { return type; }
    public int getStock() { return stock; }
    public double getPrice() { return price; }

    // Setters with validation
    public void setMenuId(int menuId) { this.menuId = menuId; }
    public void setMenuName(String menuName) { this.menuName = menuName; }
    public void setCategory(Category category) { this.category = category; }
    public void setType(Type type) { this.type = type; }
    
    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("Stock tidak boleh negatif");
        this.stock = stock;
    }
    
    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Harga tidak boleh negatif");
        this.price = price;
    }

    @Override
    public String toString() {
        return menuName + " (" + category + ") - Rp" + price + " | Stok: " + stock;
    }
}