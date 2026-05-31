package Builder;

public class Product {
    private String name;
    private String description;
    private double price;
    private int quantity;

    private Product(ProductBuilder builder) {
        this.name = builder.name;
        this.description = builder.description;
        this.price = builder.price;
        this.quantity = builder.quantity;
    }

    @Override
    public String toString() {
        return "Product [name=" + name + ", description=" + description + ", price=" + price + ", quantity=" + quantity + "]";
    }

    public static class ProductBuilder {
        private String name;
        private String description;
        private double price;
        private int quantity;

        public ProductBuilder setName(String name) {
            this.name = name;
            return this;
        }
        public ProductBuilder setDescription(String description) {
            this.description = description;
            return this;
        }
        public ProductBuilder setPrice(double price) {
            this.price = price;
            return this;
        }
        public ProductBuilder setQuantity(int quantity) {
            this.quantity = quantity;
            return this;
        }
        public Product build() {
            return new Product(this);
        }
    }
}
