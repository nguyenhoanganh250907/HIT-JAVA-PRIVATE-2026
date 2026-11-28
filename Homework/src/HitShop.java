import model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class HitShop {
    static Scanner sc = new Scanner(System.in);
    static ProductService productService = new ProductServiceImpl();
    static OrderServiceImpl orderService = new OrderServiceImpl();
    static int ID = 1;
    static String addidOrder(){
        return String.format("OD%02d", ID++);
    }
    static String idOrder = addidOrder();
    static Customer customer;

    public static void main(String[] args) {
        System.out.print("Nhập ID khách hàng: ");
        String customerId = sc.nextLine();
        System.out.print("Nhập tên khách hàng: ");
        String customerName = sc.nextLine();
        System.out.print("Nhập số điện thoại: ");
        String phone = sc.nextLine();
        customer = new Customer(customerId, customerName, phone);
        int choice = -1;
        do {
            System.out.println("============HIT SHOP============");
            System.out.println("1. Thêm đơn hàng");
            System.out.println("2. Xem danh sách đơn hàng");
            System.out.println("3. Sửa đơn hàng theo ID");
            System.out.println("4. Xóa đơn hàng theo ID");
            System.out.println("5. Kiểm tra sản phẩm có đắt không");
            System.out.println("6. Thanh toán đơn hàng");
            System.out.println("7. Lưu danh sách đơn hàng ra file");
            System.out.println("8. Đọc danh sách đơn hàng từ file");
            System.out.println("0. Thoát");
            System.out.print("Nhap lua chon: ");
            try {
                choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1 -> addOrder();
                    case 2 -> orderService.printOrders();
                    case 3 -> {
                        if (orderService.getOrder().isEmpty()) {
                            System.out.println("Giỏ hàng đang trống.");
                            break;
                        }
                        orderService.printOrders();
                        System.out.print("Nhập ID đơn hàng cần sửa: ");
                        String idFix = sc.nextLine();
                        try {
                            orderService.updateOrder(idFix);
                        }catch (IllegalArgumentException e){
                            System.out.println(e.getMessage());
                        }
                    }
                    case 4 -> {
                        if (orderService.getOrder().isEmpty()) {
                            System.out.println("Giỏ hàng đang trống");
                            break;
                        }
                        orderService.printOrders();
                        System.out.print("Nhập ID đơn hàng cần xoá: ");
                        String idDele = sc.nextLine();
                        try {
                            orderService.deleteOrder(idDele);
                        }catch (IllegalArgumentException e){
                            System.out.println(e.getMessage());
                        }
                    }
                    case 5 -> checkOrder();
                    case 6 -> {
                        System.out.print("Nhập ID đơn hàng cần thanh toán: ");
                        String payId = sc.nextLine();
                        try {
                            orderPayment(payId);
                        }catch (IllegalArgumentException e){
                            System.out.println(e.getMessage());
                        }
                    }
                    case 7 -> {
                        Path path = Path.of("orders.txt");
                        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                            for (Order i : orderService.getOrder()) {
                                String line = String.format("%s|%s|%s|%d",i.getId(),i.getCustomer().getId(),i.getProduct().getId(),i.getQuantity());
                                writer.write(line);
                                writer.newLine();
                            }
                            System.out.println("Lưu danh sách đơn hàng thành công.");
                        } catch (IOException e) {
                            System.out.println("Không thể ghi file.");
                        }
                    }
                    case 8 -> {
                        Path path = Path.of("orders.txt");
                        if (!Files.exists(path)) {
                            System.out.println("File orders.txt không tồn tại.");
                            return;
                        }
                        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                            String line;
                            boolean isEmpty = true;
                            while ((line = reader.readLine()) != null) {
                                System.out.println(line);
                                isEmpty = false;
                            }
                            if (isEmpty) {
                                System.out.println("File orders.txt đang trống.");
                            }
                        } catch (IOException e) {
                            System.out.println("Không thể đọc file.");
                        }
                    }
                    case 0 -> System.out.println("Kết thúc.");
                    default -> System.out.println("Lựa chọn không hợp lệ!");
                }
            }catch (NumberFormatException e) {
                System.out.println("Lựa chọn phải là số nguyên.");
            }
        } while (choice != 0);
    }


    static void addOrder() {
        System.out.println("=== Chọn loại sản phẩm ===");
        System.out.println("1. Product - Sản phẩm thông thường");
        System.out.println("2. Book - Sách");
        System.out.println("3. Cake - Bánh");
        System.out.print("Nhập lựa chọn: ");
        int choice = Integer.parseInt(sc.nextLine());
        try {
            if (choice < 1 || choice > 3) {
                throw new IllegalArgumentException("Lựa chọn không hợp lệ!");
            }
            System.out.print("Nhập mã sản phẩm: ");
            String idItem = sc.nextLine();
            System.out.print("Nhập tên sản phẩm: ");
            String nameItem = sc.nextLine();
            System.out.print("Nhập giá sản phẩm: ");
            double priceItem = Double.parseDouble(sc.nextLine());
            if (priceItem <= 0){
                throw new IllegalArgumentException("Giá phải lơn hơn 0");
            }
            System.out.print("Nhập số lượng tồn kho: ");
            int stockItem = Integer.parseInt(sc.nextLine());
            if (stockItem <= 0) {
                throw new IllegalArgumentException("Số lượng tồn kho phải lớn hơn 0.");
            }
            System.out.print("Nhập số lượng mua: ");
            int quantityItem = Integer.parseInt(sc.nextLine());
            if (quantityItem <= 0 || quantityItem > stockItem) {
                throw new IllegalArgumentException("Số lượng mua phải lớn hơn 0 và không lớn hơn số tổn kho.");
            }
            Product product = null;
            Order order;
            switch (choice) {
                case 1:
                    product = new GeneralProduct(idItem, nameItem, priceItem, stockItem);
                    break;
                case 2:
                    System.out.print("Nhập tên tác giả: ");
                    String authorItem = sc.nextLine();
                    product = new Book(idItem, nameItem, priceItem, stockItem, authorItem);
                    break;
                case 3:
                    System.out.print("Nhập thương hiệu: ");
                    String brandItem = sc.nextLine();
                    product = new Cake(idItem, nameItem, priceItem, stockItem, brandItem);
                    break;
            }
            productService.addProduct(product);
            order = new Order(idOrder, customer, product, quantityItem);
            orderService.addOrder(order);
            idOrder = addidOrder();
        }catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
    }

    static void checkOrder() {
        System.out.print("Nhập ID sản phẩm cần kiểm tra: ");
        String idCheck = sc.nextLine();
        try {
            Product product = productService.findById(idCheck);
            String status = product.isExpensive() ? "Đắt" : "Không đắt";
            System.out.printf("ID sản phẩm: %s | %s | %.2f | %s%n",product.getId(),product.getName(),product.getPrice(),status);
        }catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
    }

    static void orderPayment(String idPayment){
        for (Order i : orderService.getOrder()){
            if (i.getId().equalsIgnoreCase(idPayment)){
                System.out.println("Chọn hình thức thanh toán!");
                System.out.println("1. Thanh toán qua MoMo");
                System.out.println("2. Thanh toán qua Ngân Hàng");
                System.out.print("Nhập lựa chọn: ");
                int choice = Integer.parseInt(sc.nextLine());
                if (choice != 1 && choice != 2){
                    throw new IllegalArgumentException("Lựa chọn không hợp lệ!");
                }else if (choice == 1){
                    PaymentService paymentService = new MoMoPaymentService();
                    paymentService.pay(idPayment);
                    return;
                }else {
                    PaymentService paymentService = new BankPaymentService();
                    paymentService.pay(idPayment);
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Không tìm thấy đơn hàng!");
    }
}