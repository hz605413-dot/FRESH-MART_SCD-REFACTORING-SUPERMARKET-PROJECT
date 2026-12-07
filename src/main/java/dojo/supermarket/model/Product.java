package dojo.supermarket.model;

import java.util.Objects;

/**
 * Represents a product available in FreshMart.
 *
 * REFACTORING: 1. Added category support for multiple retail departments. 2.
 * Preserved the original two-argument constructor for compatibility. 3. Added a
 * three-argument constructor for categorized products. 4. Kept product
 * properties immutable. 5. Included category in product equality and hash
 * calculation.
 */
public class Product {

    private final String name;
    private final ProductUnit unit;
    private final String category;

    // REFACTORING: Backward-compatible constructor for existing tests.
    public Product(String name, ProductUnit unit) {
        this(name, unit, "Other Items");
    }

    // REFACTORING: New constructor supports product categories.
    public Product(String name, ProductUnit unit, String category) {
        this.name = Objects.requireNonNull(name, "Product name cannot be null");
        this.unit = Objects.requireNonNull(unit, "Product unit cannot be null");
        this.category = Objects.requireNonNull(category, "Product category cannot be null");
    }

    public String getName() {
        return name;
    }

    public ProductUnit getUnit() {
        return unit;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Product product = (Product) object;

        return Objects.equals(name, product.name)
                && unit == product.unit
                && Objects.equals(category, product.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, unit, category);
    }
}
