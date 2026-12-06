package dojo.supermarket;

import java.util.Locale;

import dojo.supermarket.model.Discount;
import dojo.supermarket.model.ProductUnit;
import dojo.supermarket.model.Receipt;
import dojo.supermarket.model.ReceiptItem;

/**
 * Formats and prints supermarket receipts.
 *
 * REFACTORING: 1. Extracted reusable receipt-line formatting. 2. Used
 * StringBuilder for efficient string construction. 3. Improved variable and
 * method naming. 4. Centralized receipt column configuration. 5. Improved
 * readability of quantity and price formatting.
 */
public class ReceiptPrinter {

    private static final int DEFAULT_COLUMNS = 40;

    private final int columns;

    public ReceiptPrinter() {
        this(DEFAULT_COLUMNS);
    }

    public ReceiptPrinter(int columns) {

        // REFACTORING: Validate formatting configuration.
        if (columns <= 0) {
            throw new IllegalArgumentException(
                    "Receipt columns must be greater than zero."
            );
        }

        this.columns = columns;
    }

    /**
     * Creates the complete receipt text.
     */
    public String printReceipt(Receipt receipt) {

        StringBuilder result = new StringBuilder();

        for (ReceiptItem item : receipt.getItems()) {
            result.append(formatReceiptItem(item));
        }

        for (Discount discount : receipt.getDiscounts()) {
            result.append(formatDiscount(discount));
        }

        result.append('\n');
        result.append(formatTotal(receipt));

        return result.toString();
    }

    /**
     * Formats an individual product entry.
     */
    private String formatReceiptItem(ReceiptItem item) {

        String productName = item.getProduct().getName();
        String totalPrice = formatPrice(item.getTotalPrice());

        StringBuilder result = new StringBuilder(
                formatLine(productName, totalPrice)
        );

        if (item.getQuantity() != 1) {

            result.append("  ")
                    .append(formatPrice(item.getPrice()))
                    .append(" * ")
                    .append(formatQuantity(item))
                    .append('\n');
        }

        return result.toString();
    }

    /**
     * Formats an applied discount.
     */
    private String formatDiscount(Discount discount) {

        String description = discount.getDescription()
                + "(" + discount.getProduct().getName() + ")";

        String discountValue = formatPrice(
                discount.getDiscountAmount()
        );

        return formatLine(description, discountValue);
    }

    /**
     * Formats the final receipt total.
     */
    private String formatTotal(Receipt receipt) {

        return formatLine(
                "Total: ",
                formatPrice(receipt.getTotalPrice())
        );
    }

    /**
     * Aligns the value to the right side of the receipt.
     *
     * REFACTORING: Replaced manual whitespace loops with String.repeat() for
     * clearer formatting.
     */
    private String formatLine(String name, String value) {

        int whitespaceSize = Math.max(
                0,
                columns - name.length() - value.length()
        );

        return name
                + " ".repeat(whitespaceSize)
                + value
                + '\n';
    }

    private static String formatPrice(double price) {
        return String.format(Locale.UK, "%.2f", price);
    }

    private static String formatQuantity(ReceiptItem item) {

        return ProductUnit.Each.equals(item.getProduct().getUnit())
                ? String.format(Locale.UK, "%.0f", item.getQuantity())
                : String.format(Locale.UK, "%.3f", item.getQuantity());
    }
}
