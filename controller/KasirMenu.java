package projectbp2.controller;

import projectbp2.model.Menu;
import projectbp2.model.Order;
import projectbp2.model.OrderDetail;
import projectbp2.model.Payment;
import projectbp2.service.MenuService;
import projectbp2.service.OrderService;
import projectbp2.service.PaymentService;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class KasirMenu {
    private final Scanner scanner;
    private final MenuService menuService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private List<OrderDetail> currentOrder;

    public KasirMenu(Scanner scanner, MenuService menuService, 
                    OrderService orderService, PaymentService paymentService) {
        this.scanner = scanner;
        this.menuService = menuService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.currentOrder = new ArrayList<>();
    }

    public void showMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== KASIR MENU ===");
            System.out.println("1. Buat Pesanan");
            System.out.println("2. Proses Pembayaran");
            System.out.println("3. Lihat Menu");
            System.out.println("4. Logout");
            System.out.print("Pilihan: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    createOrder();
                    break;
                case 2:
                    processPayment();
                    break;
                case 3:
                    showAllMenus();
                    break;
                case 4:
                    running = false;
                    currentOrder.clear();
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
    }

    private void createOrder() {
        boolean addingItems = true;
        while (addingItems) {
            showAllMenus();
            System.out.print("\nMasukkan ID Menu (0 untuk selesai): ");
            int menuId = scanner.nextInt();
            
            if (menuId == 0) {
                addingItems = false;
                continue;
            }

            System.out.print("Jumlah: ");
            int quantity = scanner.nextInt();

            Menu menu = menuService.getMenuById(menuId);
            if (menu == null) {
                System.out.println("Menu tidak ditemukan!");
                continue;
            }

            if (menu.getStock() < quantity) {
                System.out.println("Stok tidak mencukupi!");
                continue;
            }

            double subtotal = menu.getPrice() * quantity;
            currentOrder.add(new OrderDetail(0, 0, menuId, quantity, subtotal));
            System.out.println(menu.getMenuName() + " ditambahkan ke pesanan!");
        }

        if (!currentOrder.isEmpty()) {
            confirmOrder();
        }
    }

    private void confirmOrder() {
        System.out.println("\n=== RINGKASAN PESANAN ===");
        double total = 0;
        
        for (OrderDetail item : currentOrder) {
            Menu menu = menuService.getMenuById(item.getMenuId());
            System.out.println(menu.getMenuName() + " x" + item.getQuantity() + " = Rp" + item.getSubtotal());
            total += item.getSubtotal();
        }
        
        System.out.println("TOTAL: Rp" + total);
        System.out.print("Konfirmasi pesanan (y/n)? ");
        String confirm = scanner.next();
        
        if (confirm.equalsIgnoreCase("y")) {
            try {
                Order order = new Order(0, 1, total, Order.Status.PENDING, 
                                      Timestamp.from(Instant.now()), currentOrder);
                int orderId = orderService.createOrder(order);
                
                if (orderId > 0) {
                    System.out.println("Pesanan berhasil dibuat! ID: " + orderId);
                    currentOrder.clear();
                } else {
                    System.out.println("Gagal membuat pesanan!");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void processPayment() {
    System.out.print("\nMasukkan ID Order: ");
    int orderId = scanner.nextInt();
    scanner.nextLine(); // Consume newline
    
    try {
        // 1. Get order info
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            System.out.println("❌ Order tidak ditemukan!");
            return;
        }

        // 2. Tampilkan total
        System.out.println("Total Pembayaran: Rp" + order.getTotalPrice());

        // 3. Input metode pembayaran dengan validasi
        Payment.Method method;
        while (true) {
            System.out.print("Metode Pembayaran (CASH/E_WALLET): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                method = Payment.Method.valueOf(input);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("❌ Hanya menerima CASH/E_WALLET!");
            }
        }

        // 4. Input amount untuk CASH
        double amount = order.getTotalPrice();
        if (method == Payment.Method.CASH) {
            System.out.print("Masukkan Jumlah Pembayaran: ");
            amount = scanner.nextDouble();
            scanner.nextLine();
        }

        // 5. Proses pembayaran
        Payment payment = paymentService.processPayment(orderId, method, amount);
        
        // 6. Update status payment menjadi 'completed'  // <-- INI YANG DITAMBAHKAN
        paymentService.updatePaymentStatus(payment.getPaymentId(), Payment.Status.COMPLETED);
        
        // 7. Update status order (jika diperlukan)
        orderService.updateOrderStatus(orderId, Order.Status.COMPLETED);
        
        System.out.println("✅ Pembayaran berhasil! Reference: " + payment.getPaymentReference());

    } catch (Exception e) {
        System.out.println("❌ Error: " + e.getMessage());
    }
}

    private void showAllMenus() {
        System.out.println("\n=== DAFTAR MENU ===");
        List<Menu> menus = menuService.getAllMenu();
        System.out.println("ID  | Nama Menu | Kategori | Harga | Stok");
        System.out.println("------------------------------------------");
        menus.forEach(menu -> System.out.println(
            String.format("%-3d | %-10s | %-9s | %-6.0f | %-4d",
                menu.getMenuId(),
                menu.getMenuName(),
                menu.getCategory(),
                menu.getPrice(),
                menu.getStock()
            )
        ));
    }
}