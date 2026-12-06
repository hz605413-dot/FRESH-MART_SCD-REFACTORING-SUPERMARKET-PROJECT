package dojo.supermarket.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles supermarket checkout operations.
 *
 * REFACTORING: 1. Improved naming and readability. 2. Used a final offer
 * collection reference. 3. Simplified checkout processing. 4. Removed
 * unnecessary temporary variables.
 */
public class Teller {

    private final SupermarketCatalog catalog;

    // REFACTORING: Final reference prevents reassignment of the offer map.
    private final Map<Product, Offer> offers = new HashMap<>();

    public Teller(SupermarketCatalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Registers a special offer for a product.
     */
    public void addSpecialOffer(
            SpecialOfferType offerType,
            Product product,
            double argument) {

        offers.put(product, new Offer(offerType, product, argument));
    }

    /**
     * Processes the shopping cart and generates a receipt.
     *
     * REFACTORING: Improved naming and removed unnecessary intermediate
     * variables while keeping checkout responsibilities clear.
     */
    public Receipt checksOutArticlesFrom(ShoppingCart shoppingCart) {

        Receipt receipt = new Receipt();

        for (ProductQuantity item : shoppingCart.getItems()) {

            Product product = item.getProduct();
            double quantity = item.getQuantity();

            double unitPrice = catalog.getUnitPrice(product);
            double totalPrice = quantity * unitPrice;

            receipt.addProduct(
                    product,
                    quantity,
                    unitPrice,
                    totalPrice
            );
        }

        shoppingCart.handleOffers(receipt, offers, catalog);

        return receipt;
    }
}
