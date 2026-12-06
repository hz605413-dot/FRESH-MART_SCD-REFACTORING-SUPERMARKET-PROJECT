package com.supermarket.dto;

import dojo.supermarket.model.ProductUnit;

public record ProductResponse(
        String name,
        ProductUnit unit,
        double price
        ) {

}
