package projectbp2.controller;

import projectbp2.model.User;
import projectbp2.service.UserService;
import java.util.Scanner;

public class MainController {
    private final Scanner scanner;
    private final UserService userService;
    private final AdminMenu adminMenu;
    private final KasirMenu kasirMenu;

    public MainController(Scanner scanner, UserService userService, 
                         AdminMenu adminMenu, KasirMenu kasirMenu) {
        this.scanner = scanner;
        this.userService = userService;
        this.adminMenu = adminMenu;
        this.kasirMenu = kasirMenu;
    }

    public void run() {
        boolean isRunning = true;
        while (isRunning) {
            System.out.println("\n=== APLIKASI BENING PLUS ===");
            System.out.println("1. Login");
            System.out.println("2. Keluar");
            System.out.print("Pilihan: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    isRunning = false;
                    System.out.println("Aplikasi ditutup.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
    }

    private void login() {
        System.out.print("\nUsername: ");
        String username = scanner.nextLine();
        
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            User user = userService.login(username, password);
            
            if (user.getRole() == User.Role.ADMIN) {
                System.out.println("\nLogin sebagai Admin berhasil!");
                adminMenu.showMenu();
            } else {
                System.out.println("\nLogin sebagai Kasir berhasil!");
                kasirMenu.showMenu();
            }
        } catch (Exception e) {
            System.out.println("Login gagal: " + e.getMessage());
        }
    }
}