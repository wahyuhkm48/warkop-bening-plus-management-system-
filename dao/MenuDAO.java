package projectbp2.dao;

import projectbp2.model.Menu;
import projectbp2.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {
    // CREATE
    public boolean addMenu(Menu menu) throws SQLException {
        String sql = "INSERT INTO menu (menu_name, category, type, price, stock) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, menu.getMenuName());
            stmt.setString(2, menu.getCategory().getDbValue());
            stmt.setString(3, menu.getType().getDbValue());
            stmt.setDouble(4, menu.getPrice());
            stmt.setInt(5, menu.getStock());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        menu.setMenuId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    // READ
    public Menu getMenuById(int menuId) throws SQLException {
        String sql = "SELECT * FROM menu WHERE menu_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, menuId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMenu(rs);
                }
            }
        }
        return null;
    }

    public List<Menu> getAllMenu() throws SQLException {
        List<Menu> menus = new ArrayList<>();
        String sql = "SELECT * FROM menu";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                menus.add(mapResultSetToMenu(rs));
            }
        }
        return menus;
    }

    // UPDATE
    public boolean updateMenu(Menu menu) throws SQLException {
        String sql = "UPDATE menu SET menu_name = ?, category = ?, type = ?, price = ?, stock = ? WHERE menu_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, menu.getMenuName());
            stmt.setString(2, menu.getCategory().getDbValue());
            stmt.setString(3, menu.getType().getDbValue());
            stmt.setDouble(4, menu.getPrice());
            stmt.setInt(5, menu.getStock());
            stmt.setInt(6, menu.getMenuId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean deleteMenu(int menuId) throws SQLException {
        String sql = "DELETE FROM menu WHERE menu_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, menuId);
            return stmt.executeUpdate() > 0;
        }
    }

    // Stock Management
    public boolean reduceStock(Connection conn, int menuId, int quantity) throws SQLException {
        String sql = "UPDATE menu SET stock = stock - ? WHERE menu_id = ? AND stock >= ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, menuId);
            stmt.setInt(3, quantity);
            return stmt.executeUpdate() > 0;
        }
    }

    // Helper Method
    private Menu mapResultSetToMenu(ResultSet rs) throws SQLException {
        return new Menu(
            rs.getInt("menu_id"),
            rs.getString("menu_name"),
            Menu.Category.valueOf(rs.getString("category").toUpperCase()),
            Menu.Type.valueOf(rs.getString("type").toUpperCase()),
            rs.getInt("stock"),
            rs.getDouble("price")
        );
    }
    
    public boolean isStockAvailable(int menuId, int quantity) throws SQLException {
    String sql = "SELECT stock >= ? FROM menu WHERE menu_id = ?";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, quantity);
        stmt.setInt(2, menuId);
        try (ResultSet rs = stmt.executeQuery()) {
            return rs.next() && rs.getBoolean(1);
        }
    }
}
}