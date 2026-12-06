package dojo.supermarket.model;

/**
 * Represents a special offer applied to a supermarket product.
 *
 * REFACTORING: 1. Applied encapsulation by making fields private. 2. Made
 * fields final to prevent unintended modification. 3. Added getter methods to
 * provide controlled access. 4. Improved documentation and readability.
 */
public class Offer {

    // REFACTORING: Private fields prevent direct external access.
    private final SpecialOfferType offerType;
    private final Product product;
    private final double argument;

    public Offer(
            SpecialOfferType offerType,
            Product product,
            double argument) {

        // REFACTORING: Constructor initializes immutable offer properties.
        this.offerType = offerType;
        this.product = product;
        this.argument = argument;
    }

    // REFACTORING: Getter methods provide controlled access to fields.
    public SpecialOfferType getOfferType() {
        return offerType;
    }

    public Product getProduct() {
        return product;
    }

    public double getArgument() {
        return argument;
    }
}
