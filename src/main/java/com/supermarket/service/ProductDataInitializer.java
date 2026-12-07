package com.supermarket.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.entity.ProductEntity;
import com.supermarket.repository.InMemorySupermarketCatalog;
import com.supermarket.repository.ProductRepository;

import dojo.supermarket.model.Product;

@Component
public class ProductDataInitializer implements ApplicationRunner {

    private final ProductRepository productRepository;
    private final InMemorySupermarketCatalog catalog;

    public ProductDataInitializer(
            ProductRepository productRepository,
            InMemorySupermarketCatalog catalog
    ) {
        this.productRepository = productRepository;
        this.catalog = catalog;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (productRepository.count() == 0) {
            catalog.getAllProducts().forEach(product -> {
                ProductEntity entity = new ProductEntity(
                        product.getName(), product.getCategory(), product.getUnit().name(),
                        catalog.getUnitPrice(product), null, null
                );
                productRepository.save(entity);
            });
            return;
        }

        // Update the units of existing catalogue products without deleting user data.
        for (Product product : catalog.getAllProducts()) {
            productRepository.findByNameIgnoreCase(product.getName())
                    .ifPresent(existing -> {
                        String correctUnit = product.getUnit().name();
                        if (!correctUnit.equals(existing.getUnit())) {
                            existing.setUnit(correctUnit);
                            productRepository.save(existing);
                        }
                    });
        }
    }
}
