package projectbp2.service;

import projectbp2.dao.MenuDAO;
import projectbp2.model.Menu;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class MenuService {
    private final MenuDAO menuDAO;

    public MenuService(MenuDAO menuDAO) {
        this.menuDAO = menuDAO;
    }

    public boolean addMenu(Menu menu) {
        try {
            return menuDAO.addMenu(menu);
        } catch (SQLException e) {
            System.err.println("Error adding menu: " + e.getMessage());
            return false;
        }
    }

    public boolean updateMenu(Menu menu) {
        try {
            return menuDAO.updateMenu(menu);
        } catch (SQLException e) {
            System.err.println("Error updating menu: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteMenu(int menuId) {
        try {
            return menuDAO.deleteMenu(menuId);
        } catch (SQLException e) {
            System.err.println("Error deleting menu: " + e.getMessage());
            return false;
        }
    }

    public List<Menu> getAllMenu() {
        try {
            return menuDAO.getAllMenu();
        } catch (SQLException e) {
            System.err.println("Error getting menu list: " + e.getMessage());
            return List.of();
        }
    }

    public Menu getMenuById(int menuId) {
        try {
            return menuDAO.getMenuById(menuId);
        } catch (SQLException e) {
            System.err.println("Error getting menu: " + e.getMessage());
            return null;
        }
    }

    public boolean reduceStock(Connection conn, int menuId, int quantity) throws SQLException {
        return menuDAO.reduceStock(conn, menuId, quantity);
    }

    public boolean isStockAvailable(int menuId, int quantity) {
        try {
            return menuDAO.isStockAvailable(menuId, quantity);
        } catch (SQLException e) {
            System.err.println("Error checking stock: " + e.getMessage());
            return false;
        }
    }
}