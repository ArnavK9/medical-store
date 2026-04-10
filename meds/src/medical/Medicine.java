package medical;

public class Medicine {
    public int id, quantity;
    public String name, company, category, expiry;
    public double price;

    public Medicine(int id, String name, String company, String category, int quantity, double price, String expiry) {
        this.id = id; this.name = name; this.company = company; this.category = category;
        this.quantity = quantity; this.price = price; this.expiry = expiry;
    }
}
