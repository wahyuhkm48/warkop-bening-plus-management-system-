package projectbp2.controller;

import projectbp2.model.Menu;
import projectbp2.service.MenuService;
import projectbp2.service.OrderService;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final Scanner scanner;
    private final MenuService menuService;
    private final OrderService orderService;

    public AdminMenu(Scanner scanner, MenuService menuService, OrderService orderService) {
        this.scanner = scanner;
        this.menuService = menuService;
        this.orderService = orderService;
    }

    public void showMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== ADMIN MENU ===");
            System.out.println("1. Kelola Menu");
            System.out.println("2. Lihat Laporan Transaksi");
            System.out.println("3. Logout");
            System.out.print("Pilihan: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    manageMenu();
                    break;
                case 2:
                    viewTransactionReport();
                    break;
                case 3:
                    running = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
    }

    private void manageMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== KELOLA MENU ===");
            System.out.println("1. Tambah Menu");
            System.out.println("2. Edit Menu");
            System.out.println("3. Hapus Menu");
            System.out.println("4. Lihat Daftar Menu");
            System.out.println("5. Kembali");
            System.out.print("Pilihan: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addMenu();
                    break;
                case 2:
                    editMenu();
                    break;
                case 3:
                    deleteMenu();
                    break;
                case 4:
                    listMenus();
                    break;
                case 5:
                    back = true;
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
    }

    private void addMenu() {
        System.out.println("\n=== TAMBAH MENU ===");
        System.out.print("Nama Menu: ");
        String name = scanner.nextLine();

        System.out.print("Kategori (SIGNATURE/NON_SIGNATURE/JUS/MAIN_COURSE/SNACK): ");
        Menu.Category category = Menu.Category.valueOf(scanner.nextLine().toUpperCase());

        System.out.print("Tipe (HOT/ICE/NONE): ");
        Menu.Type type = Menu.Type.valueOf(scanner.nextLine().toUpperCase());

        System.out.print("Harga: ");
        double price = scanner.nextDouble();

        System.out.print("Stok: ");
        int stock = scanner.nextInt();

        Menu menu = new Menu(0, name, category, type, stock, price);
        if (menuService.addMenu(menu)) {
            System.out.println("Menu berhasil ditambahkan!");
        } else {
            System.out.println("Gagal menambahkan menu!");
        }
    }

    private void editMenu() {
        listMenus();
        System.out.print("\nPilih ID Menu yang akan diedit: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        Menu menu = menuService.getMenuById(id);
        if (menu == null) {
            System.out.println("Menu tidak ditemukan!");
            return;
        }

        System.out.println("\n=== EDIT MENU ===");
        System.out.println("Kosongkan jika tidak ingin mengubah");

        System.out.print("Nama Menu [" + menu.getMenuName() + "]: ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) menu.setMenuName(name);

        System.out.print("Kategori [" + menu.getCategory() + "]: ");
        String category = scanner.nextLine();
        if (!category.isEmpty()) menu.setCategory(Menu.Category.valueOf(category.toUpperCase()));

        System.out.print("Tipe [" + menu.getType() + "]: ");
        String type = scanner.nextLine();
        if (!type.isEmpty()) menu.setType(Menu.Type.valueOf(type.toUpperCase()));

        System.out.print("Harga [" + menu.getPrice() + "]: ");
        String price = scanner.nextLine();
        if (!price.isEmpty()) menu.setPrice(Double.parseDouble(price));

        System.out.print("Stok [" + menu.getStock() + "]: ");
        String stock = scanner.nextLine();
        if (!stock.isEmpty()) menu.setStock(Integer.parseInt(stock));

        if (menuService.updateMenu(menu)) {
            System.out.println("Menu berhasil diupdate!");
        } else {
            System.out.println("Gagal mengupdate menu!");
        }
    }

    private void deleteMenu() {
        listMenus();
        System.out.print("\nPilih ID Menu yang akan dihapus: ");
        int id = scanner.nextInt();

        if (menuService.deleteMenu(id)) {
            System.out.println("Menu berhasil dihapus!");
        } else {
            System.out.println("Gagal menghapus menu!");
        }
    }

    private void listMenus() {
        System.out.println("\n=== DAFTAR MENU ===");
        List<Menu> menus = menuService.getAllMenu();
        menus.forEach(menu -> System.out.println(
            menu.getMenuId() + " | " + 
            menu.getMenuName() + " | " + 
            menu.getCategory() + " | " + 
            menu.getPrice() + " | " + 
            menu.getStock()
        ));
    }

    private void viewTransactionReport() {
        System.out.println("\n=== LAPORAN TRANSAKSI ===");
        // Implementasi laporan transaksi
        System.out.println("Fitur dalam pengembangan...");
    }
}