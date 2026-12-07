package com.supermarket.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.supermarket.dto.ProductResponse;
import com.supermarket.repository.InMemorySupermarketCatalog;

@Service
public class ProductService {

    private final InMemorySupermarketCatalog catalog;

    public ProductService(InMemorySupermarketCatalog catalog) {
        this.catalog = catalog;
    }

    public List<ProductResponse> getAllProducts() {
        return catalog.getAllProducts()
                .stream()
                .map(product -> new ProductResponse(
                        product.getName(),
                        product.getUnit(),
                        catalog.getUnitPrice(product),
                        product.getCategory()
                ))
                .toList();
    }
}
