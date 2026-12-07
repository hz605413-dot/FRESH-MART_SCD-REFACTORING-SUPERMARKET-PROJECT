package com.supermarket.service;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.supermarket.dto.ProductResponse;
import com.supermarket.entity.ProductEntity;
import com.supermarket.repository.ProductRepository;

import dojo.supermarket.model.ProductUnit;

@Service
public class ProductService {

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "Fruits",
            "Vegetables",
            "Cooking Items",
            "Clothes",
            "Shoes",
            "Cosmetics",
            "Snacks",
            "Other Items"
    );

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductResponse addProduct(
            String name,
            String category,
            String unit,
            double price,
            MultipartFile image
    ) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Product name is required."
            );
        }

        if (category == null || !ALLOWED_CATEGORIES.contains(category.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid product category."
            );
        }

        if (unit == null || unit.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Product unit is required."
            );
        }

        ProductUnit productUnit;

        try {
            productUnit = ProductUnit.valueOf(unit.trim());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unit must be Each or Kilo."
            );
        }

        if (!Double.isFinite(price) || price <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a valid price greater than zero."
            );
        }

        if (productRepository.existsByNameIgnoreCase(name.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A product with this name already exists."
            );
        }

        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Product image is required."
            );
        }

        String contentType = image.getContentType();

        if (contentType == null
                || !Set.of("image/jpeg", "image/png", "image/webp")
                        .contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only JPG, PNG, and WEBP images are allowed."
            );
        }

        try {
            ProductEntity entity = new ProductEntity(
                    name.trim(),
                    category.trim(),
                    productUnit.name(),
                    price,
                    image.getBytes(),
                    contentType
            );

            return toResponse(productRepository.save(entity));

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unable to read the uploaded image."
            );
        }
    }

    @Transactional
    public void deleteProduct(Long id) {
        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found."
                ));

        productRepository.delete(product);
    }

    public ProductEntity getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found."
                ));
    }

    private ProductResponse toResponse(ProductEntity entity) {
        return new ProductResponse(
                entity.getId(),
                entity.getName(),
                ProductUnit.valueOf(entity.getUnit()),
                entity.getPrice(),
                entity.getCategory(),
                entity.getImageData() == null
                ? null
                : "/api/products/" + entity.getId() + "/image"
        );
    }
}
