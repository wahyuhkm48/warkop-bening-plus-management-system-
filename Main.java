package projectbp2;

import projectbp2.controller.AdminMenu;
import projectbp2.controller.KasirMenu;
import projectbp2.controller.MainController;
import projectbp2.dao.*;
import projectbp2.service.*;
import projectbp2.util.DatabaseConnection;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Initialize dependencies
        Scanner scanner = new Scanner(System.in);
        
        // DAOs
        MenuDAO menuDAO = new MenuDAO();
        OrderDAO orderDAO = new OrderDAO();
        PaymentDAO paymentDAO = new PaymentDAO();
        UserDAO userDAO = new UserDAO();
        
        // Services
        MenuService menuService = new MenuService(menuDAO);
        OrderService orderService = new OrderService(orderDAO, menuDAO);
        PaymentService paymentService = new PaymentService(paymentDAO, orderDAO);
        UserService userService = new UserService(userDAO);
        
        // Menus
        AdminMenu adminMenu = new AdminMenu(scanner, menuService, orderService);
        KasirMenu kasirMenu = new KasirMenu(scanner, menuService, orderService, paymentService);
        
        // Main Controller
        MainController mainController = new MainController(
            scanner, 
            userService, 
            adminMenu, 
            kasirMenu
        );

        // Test database connection
        try {
            DatabaseConnection.getConnection();
            System.out.println("✅ Connected to database");
        } catch (Exception e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
            return;
        }

        // Run the app
        mainController.run();
        
        // Cleanup
        scanner.close();
    }
}