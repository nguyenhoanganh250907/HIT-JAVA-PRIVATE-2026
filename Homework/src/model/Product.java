package model;

public abstract class Product {
    private String id;
    private String name;
    private double price;
    private int stock;
    private static int count;

    public Product(String id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        count++;
    }

    public String getId(){
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public static int getCount(){
        return count;
    }

    public int getStock() {
        return stock;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name không được rỗng.");
        } else {
            this.name = name;
        }
    }

    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price phải lớn hơn 0.");
        } else {
            this.price = price;
        }
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock không được âm.");
        } else {
            this.stock = stock;
        }
    }

    @Override
    public String toString() {
        return "ID" + id + " | Sản phẩm: " + name + " | Giá: " + price + " | Tồn kho: " + stock;
    }

    public abstract boolean isExpensive();
}
