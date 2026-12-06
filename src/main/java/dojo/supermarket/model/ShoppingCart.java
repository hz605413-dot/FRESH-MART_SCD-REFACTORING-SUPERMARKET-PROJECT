package dojo.supermarket.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a customer's shopping cart.
 *
 * REFACTORING SUMMARY: 1. Removed duplicate mutable product quantity storage.
 * 2. Improved encapsulation of cart items. 3. Added defensive copying when
 * returning cart items. 4. Extracted special-offer calculations into separate
 * methods. 5. Replaced complex conditional logic with a switch statement. 6.
 * Improved variable and method naming. 7. Reduced method complexity and
 * improved readability.
 */
public class ShoppingCart {

    // REFACTORING: A single collection is now the source of truth.
    private final List<ProductQuantity> items = new ArrayList<>();

    /**
     * Returns a copy of the shopping cart items.
     *
     * REFACTORING: Defensive copying protects internal cart data.
     */
    List<ProductQuantity> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Adds one unit of a product to the cart.
     */
    void addItem(Product product) {
        addItemQuantity(product, 1.0);
    }

    /**
     * Returns aggregated quantities for each product.
     *
     * REFACTORING: The quantity map is calculated when required instead of
     * maintaining duplicate mutable data.
     */
    Map<Product, Double> productQuantities() {

        Map<Product, Double> quantities = new HashMap<>();

        for (ProductQuantity item : items) {
            quantities.merge(
                    item.getProduct(),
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
     * REFACTORING: Offer calculation has been separated from cart iteration.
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
     * Selects the appropriate discount calculation.
     *
     * REFACTORING: Replaced multiple conditional branches with a switch
     * statement.
     */
    private Discount calculateDiscount(
            Product product,
            double quantity,
            double unitPrice,
            Offer offer) {

        int quantityAsInt = (int) quantity;

        // REFACTORING: Use Offer getters instead of accessing
        // private fields directly.
        switch (offer.getOfferType()) {

            case TwoForAmount:
                return calculateTwoForAmount(
                        product, quantity, quantityAsInt,
                        unitPrice, offer
                );

            case ThreeForTwo:
                return calculateThreeForTwo(
                        product, quantity, quantityAsInt, unitPrice
                );

            case FiveForAmount:
                return calculateFiveForAmount(
                        product, quantity, quantityAsInt,
                        unitPrice, offer
                );

            case TenPercentDiscount:
                return calculatePercentageDiscount(
                        product, quantity, unitPrice, offer
                );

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

        double offerPrice = offer.getArgument();

        double total = offerPrice * (quantityAsInt / 2)
                + quantityAsInt % 2 * unitPrice;

        double discountAmount = unitPrice * quantity - total;

        return new Discount(
                product,
                "2 for " + offerPrice,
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

        // Preserve the original eligibility condition.
        if (quantityAsInt <= 2) {
            return null;
        }

        int numberOfGroups = quantityAsInt / 3;

        double discountAmount = quantity * unitPrice
                - (numberOfGroups * 2 * unitPrice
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

        double offerPrice = offer.getArgument();

        int numberOfGroups = quantityAsInt / 5;

        double discountAmount = unitPrice * quantity
                - (offerPrice * numberOfGroups
                + quantityAsInt % 5 * unitPrice);

        return new Discount(
                product,
                "5 for " + offerPrice,
                -discountAmount
        );
    }

    /**
     * Calculates a percentage-based discount.
     */
    private Discount calculatePercentageDiscount(
            Product product,
            double quantity,
            double unitPrice,
            Offer offer) {

        double percentage = offer.getArgument();

        double discountAmount
                = quantity * unitPrice * percentage / 100.0;

        return new Discount(
                product,
                percentage + "% off",
                -discountAmount
        );
    }
}
