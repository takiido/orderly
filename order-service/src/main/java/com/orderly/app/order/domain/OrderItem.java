    package com.orderly.app.order.domain;

    import java.util.Objects;
    import java.util.UUID;

    /**
     * An immutable line of an order: a positive quantity of a single product at a fixed unit price.
     *
     * <p>The unit price is captured when the order is placed, so later price changes don't affect it.
     *
     * @param productId the identifier of the product ordered
     * @param quantity the number of units ordered; must be positive
     * @param unitPrice the price of one unit
     */
    public record OrderItem(UUID productId, int quantity, Money unitPrice) {
        /**
         * Creates an order item for {@code quantity} units of the product identified by {@code productId}.
         *
         * @throws NullPointerException if {@code productId} or {@code unitPrice} is {@code null}
         * @throws IllegalArgumentException if {@code quantity} is zero or negative
         */
        public OrderItem {
            Objects.requireNonNull(productId, "productId");
            Objects.requireNonNull(unitPrice, "unitPrice");

            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be positive: " + quantity);
            }
        }

        /**
         * Returns the price of this line: the unit price multiplied by the quantity.
         *
         * @return a new {@code Money} holding the total, in the unit price's currency
         */
        public Money total() {
            return unitPrice.multiply(quantity);
        }
    }
