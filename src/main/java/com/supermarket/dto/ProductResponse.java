package com.supermarket.dto;

import dojo.supermarket.model.ProductUnit;

public record ProductResponse(
        Long id,
        String name,
        ProductUnit unit,
        double price,
        String category,
        String imageUrl
        ) {

    // Keeps compatibility with code using the previous four-argument constructor.
    public ProductResponse(
            String name,
            ProductUnit unit,
            double price,
            String category
    ) {
        this(null, name, unit, price, category, null);
    }
}
