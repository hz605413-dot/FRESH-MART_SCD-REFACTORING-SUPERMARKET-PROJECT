package com.supermarket.dto;

import dojo.supermarket.model.ProductUnit;

/**
 * Data transferred from the backend to the POS frontend.
 */
public record ProductResponse(
        String name,
        ProductUnit unit,
        double price,
        String category
        ) {}
