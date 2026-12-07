package com.supermarket.repository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Repository;

import dojo.supermarket.model.Product;
import dojo.supermarket.model.ProductUnit;
import dojo.supermarket.model.SupermarketCatalog;

@Repository
public class InMemorySupermarketCatalog implements SupermarketCatalog {

    private final Map<String, Product> products = new LinkedHashMap<>();
    private final Map<String, Double> prices = new LinkedHashMap<>();

    public InMemorySupermarketCatalog() {

        // FRUITS
        registerProduct("Apples", ProductUnit.Kilo, 250.00, "Fruits");
        registerProduct("Bananas", ProductUnit.Dozen, 180.00, "Fruits");
        registerProduct("Oranges", ProductUnit.Kilo, 200.00, "Fruits");
        registerProduct("Mangoes", ProductUnit.Kilo, 300.00, "Fruits");

        // VEGETABLES
        registerProduct("Potatoes", ProductUnit.Kilo, 100.00, "Vegetables");
        registerProduct("Tomatoes", ProductUnit.Kilo, 120.00, "Vegetables");
        registerProduct("Onions", ProductUnit.Kilo, 110.00, "Vegetables");
        registerProduct("Carrots", ProductUnit.Kilo, 130.00, "Vegetables");

        // COOKING ITEMS
        registerProduct("Rice", ProductUnit.Kilo, 300.00, "Cooking Items");
        registerProduct("Cooking Oil", ProductUnit.Each, 550.00, "Cooking Items");
        registerProduct("Sugar", ProductUnit.Kilo, 160.00, "Cooking Items");
        registerProduct("Flour", ProductUnit.Kilo, 140.00, "Cooking Items");
        registerProduct("Salt", ProductUnit.Each, 50.00, "Cooking Items");

        // CLOTHES
        registerProduct("T-Shirt", ProductUnit.Each, 850.00, "Clothes");
        registerProduct("Jeans", ProductUnit.Each, 1800.00, "Clothes");
        registerProduct("Shirt", ProductUnit.Each, 1500.00, "Clothes");

        // SHOES
        registerProduct("Sneakers", ProductUnit.Each, 2500.00, "Shoes");
        registerProduct("Formal Shoes", ProductUnit.Each, 3200.00, "Shoes");
        registerProduct("Sandals", ProductUnit.Each, 900.00, "Shoes");

        // COSMETICS
        registerProduct("Face Wash", ProductUnit.Each, 450.00, "Cosmetics");
        registerProduct("Shampoo", ProductUnit.Each, 600.00, "Cosmetics");
        registerProduct("Body Lotion", ProductUnit.Each, 750.00, "Cosmetics");
        registerProduct("Lipstick", ProductUnit.Each, 500.00, "Cosmetics");

        // SNACKS
        registerProduct("Chips", ProductUnit.Each, 80.00, "Snacks");
        registerProduct("Biscuits", ProductUnit.Each, 100.00, "Snacks");
        registerProduct("Chocolate", ProductUnit.Each, 150.00, "Snacks");
        registerProduct("Juice", ProductUnit.Each, 120.00, "Snacks");

        // OTHER ITEMS
        registerProduct("Milk", ProductUnit.Liter, 180.00, "Other Items");
        registerProduct("Bread", ProductUnit.Each, 120.00, "Other Items");
        registerProduct("Eggs", ProductUnit.Dozen, 35.00, "Other Items");
    }

    private void registerProduct(
            String name,
            ProductUnit unit,
            double price,
            String category
    ) {
        Product product = new Product(name, unit, category);
        products.put(name, product);
        prices.put(name, price);
    }

    @Override
    public void addProduct(Product product, double price) {
        Objects.requireNonNull(product, "Product cannot be null");

        if (price < 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Price must be a valid non-negative number");
        }

        products.put(product.getName(), product);
        prices.put(product.getName(), price);
    }

    @Override
    public double getUnitPrice(Product product) {
        Double price = prices.get(product.getName());

        if (price == null) {
            throw new IllegalArgumentException(
                    "Product not found: " + product.getName()
            );
        }

        return price;
    }

    public Collection<Product> getAllProducts() {
        return java.util.List.copyOf(products.values());
    }
}
