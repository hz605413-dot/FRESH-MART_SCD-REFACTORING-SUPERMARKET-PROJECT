package com.supermarket.repository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Repository;

import dojo.supermarket.model.Product;
import dojo.supermarket.model.ProductUnit;
import dojo.supermarket.model.SupermarketCatalog;

@Repository
public class InMemorySupermarketCatalog implements SupermarketCatalog {

    private final Map<String, Product> products = new LinkedHashMap<>();
    private final Map<String, Double> prices = new LinkedHashMap<>();

    public InMemorySupermarketCatalog() {
        registerProduct("Milk", ProductUnit.Each, 180.00);
        registerProduct("Bread", ProductUnit.Each, 120.00);
        registerProduct("Apples", ProductUnit.Kilo, 250.00);
        registerProduct("Rice", ProductUnit.Kilo, 300.00);
        registerProduct("Eggs", ProductUnit.Each, 35.00);
    }

    private void registerProduct(String name, ProductUnit unit, double price) {
        Product product = new Product(name, unit);
        products.put(name, product);
        prices.put(name, price);
    }

    @Override
    public void addProduct(Product product, double price) {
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
        return products.values();
    }
}
