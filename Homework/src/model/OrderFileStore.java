package model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class OrderFileStore {
    OrderServiceImpl orderService = new OrderServiceImpl();
    public void saveOrders() {
        Path path = Path.of("orders.txt");
        try(BufferedWriter writer = Files.newBufferedWriter(path,StandardCharsets.UTF_8)){
            for (Order i : orderService.getOrder()){
                String line = String.format("%s|%s|%s|%d",i.getId(),i.getCustomer().getId(),i.getProduct().getId(),i.getQuantity());
                writer.write(line);
                writer.newLine();
            }
        }catch (IOException e){
            System.out.println("Không thể lưu ra file!");
        }
    }

    public void readOrder(){
        Path path = Path.of("orders.txt");
        if (!Files.exists(path)) {
            System.out.println("File orders.txt không tồn tại!");
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path,StandardCharsets.UTF_8)){
            String line;
            boolean isEmpty = true;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                isEmpty = false;
            }
            if (isEmpty) {
                System.out.println("File orders.txt đang trống!");
            }
        } catch (IOException e) {
            System.out.println("Không thể đọc file!");
        }
    }
}



