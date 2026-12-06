package dojo.supermarket.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a customer's shopping cart.
 *
 * REFACTORING: - Improved code organization and readability. - Removed
 * duplicated product quantity storage. - Encapsulated cart data. - Extracted
 * offer calculations into smaller methods. - Used meaningful variable and
 * method names.
 */
public class ShoppingCart {

    // REFACTORING: Kept one primary collection as the source of truth.
    // Each addition remains a separate entry to preserve existing receipt behavior.
    private final List<ProductQuantity> items = new ArrayList<>();

    /**
     * Returns a copy of the cart items.
     *
     * REFACTORING: Defensive copying prevents external modification of the
     * internal cart collection.
     */
    List<ProductQuantity> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Adds one unit of a product.
     */
    void addItem(Product product) {
        addItemQuantity(product, 1.0);
    }

    /**
     * Returns aggregated quantities for each product.
     *
     * REFACTORING: The quantity map is now derived from the item list instead
     * of maintaining duplicate mutable state.
     */
    Map<Product, Double> productQuantities() {
        Map<Product, Double> quantities = new HashMap<>();

        for (ProductQuantity item : items) {
            Product product = item.getProduct();

            quantities.merge(
                    product,
                    item.getQuantity(),
                    Double::sum
            );
        }

        return quantities;
    }

    /**
     * Adds a product with the specified quantity.
     */
    public void addItemQuantity(Product product, double quantity) {
        items.add(new ProductQuantity(product, quantity));
    }

    /**
     * Applies applicable special offers to the receipt.
     *
     * REFACTORING: Extracted individual offer calculations into focused helper
     * methods to reduce method complexity.
     */
    void handleOffers(
            Receipt receipt,
            Map<Product, Offer> offers,
            SupermarketCatalog catalog) {

        Map<Product, Double> quantities = productQuantities();

        for (Map.Entry<Product, Double> entry : quantities.entrySet()) {

            Product product = entry.getKey();
            double quantity = entry.getValue();

            Offer offer = offers.get(product);

            if (offer == null) {
                continue;
            }

            double unitPrice = catalog.getUnitPrice(product);

            Discount discount = calculateDiscount(
                    product,
                    quantity,
                    unitPrice,
                    offer
            );

            if (discount != null) {
                receipt.addDiscount(discount);
            }
        }
    }

    /**
     * Determines which discount applies to a product.
     *
     * REFACTORING: Separated offer selection from cart iteration.
     */
    private Discount calculateDiscount(
            Product product,
            double quantity,
            double unitPrice,
            Offer offer) {

        int quantityAsInt = (int) quantity;

        switch (offer.offerType) {

            case TwoForAmount:
                return calculateTwoForAmount(
                        product, quantity, quantityAsInt, unitPrice, offer);

            case ThreeForTwo:
                return calculateThreeForTwo(
                        product, quantity, quantityAsInt, unitPrice);

            case FiveForAmount:
                return calculateFiveForAmount(
                        product, quantity, quantityAsInt, unitPrice, offer);

            case TenPercentDiscount:
                return calculatePercentageDiscount(
                        product, quantity, unitPrice, offer);

            default:
                return null;
        }
    }

    /**
     * Calculates a two-for-special-price discount.
     */
    private Discount calculateTwoForAmount(
            Product product,
            double quantity,
            int quantityAsInt,
            double unitPrice,
            Offer offer) {

        if (quantityAsInt < 2) {
            return null;
        }

        double total = offer.argument * (quantityAsInt / 2)
                + quantityAsInt % 2 * unitPrice;

        double discountAmount = unitPrice * quantity - total;

        return new Discount(
                product,
                "2 for " + offer.argument,
                -discountAmount
        );
    }

    /**
     * Calculates a three-for-two discount.
     */
    private Discount calculateThreeForTwo(
            Product product,
            double quantity,
            int quantityAsInt,
            double unitPrice) {

        // Preserve the original condition and calculation for now.
        if (quantityAsInt <= 2) {
            return null;
        }

        int numberOfGroups = quantityAsInt / 3;

        double discountAmount = quantity * unitPrice
                - ((numberOfGroups * 2 * unitPrice)
                + quantityAsInt % 3 * unitPrice);

        return new Discount(
                product,
                "3 for 2",
                -discountAmount
        );
    }

    /**
     * Calculates a five-for-special-price discount.
     */
    private Discount calculateFiveForAmount(
            Product product,
            double quantity,
            int quantityAsInt,
            double unitPrice,
            Offer offer) {

        if (quantityAsInt < 5) {
            return null;
        }

        int numberOfGroups = quantityAsInt / 5;

        double discountAmount = unitPrice * quantity
                - (offer.argument * numberOfGroups
                + quantityAsInt % 5 * unitPrice);

        return new Discount(
                product,
                "5 for " + offer.argument,
                -discountAmount
        );
    }

    /**
     * Calculates a percentage discount.
     */
    private Discount calculatePercentageDiscount(
            Product product,
            double quantity,
            double unitPrice,
            Offer offer) {

        double discountAmount
                = quantity * unitPrice * offer.argument / 100.0;

        return new Discount(
                product,
                offer.argument + "% off",
                -discountAmount
        );
    }
}
