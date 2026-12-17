package com.orderly.app.order.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * An order placed by a customer: one or more items, all priced in the same currency, and a status that tracks where the
 * order is in its lifecycle.
 *
 * <p>A new order is {@link OrderStatus#PENDING}. A pending order can be {@linkplain #confirm() confirmed}, and a
 * pending or confirmed order can be {@linkplain #cancel() cancelled}; once cancelled, an order can't change again. The
 * identifier, customer and items are fixed when the order is placed, so only the status changes.
 */
public class Order {
    private final UUID orderId;
    private final UUID customerId;
    private final List<OrderItem> items;
    private OrderStatus status;

    private Order(UUID orderId, UUID customerId, List<OrderItem> items) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.status = OrderStatus.PENDING;
    }

    /**
     * Places an order of {@code items} for the customer identified by {@code customerId}. The new order starts out
     * {@link OrderStatus#PENDING}.
     *
     * <p>The identifier is deliberately generated here, in the domain, rather than by the database when the order is
     * saved: a new order has its random UUID from the moment it is placed.
     *
     * <p>The order keeps its own copy of {@code items}, so later changes to the list don't affect it.
     *
     * @param customerId the identifier of the customer placing the order
     * @param items the items ordered; must not be empty, and every unit price must use the same currency
     * @return the new order
     * @throws NullPointerException if {@code customerId}, {@code items} or any item is {@code null}
     * @throws IllegalArgumentException if {@code items} is empty or its unit prices use more than one currency
     */
    public static Order place(UUID customerId, List<OrderItem> items) {
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(items, "items");

        if (items.isEmpty()) {
            throw new IllegalArgumentException("items cannot be empty");
        }

        Currency orderCurrency = items.getFirst().unitPrice().currency();

        for (OrderItem item : items) {
            if (!item.unitPrice().currency().equals(orderCurrency)) {
                throw new IllegalArgumentException("items must have the same currency");
            }
        }

        return new Order(UUID.randomUUID(), customerId, items);
    }

    /**
     * Returns the identifier this order was given when it was placed.
     *
     * @return the order's identifier
     */
    public UUID getOrderId() {
        return orderId;
    }

    /**
     * Returns the identifier of the customer who placed this order.
     *
     * @return the customer's identifier
     */
    public UUID getCustomerId() {
        return customerId;
    }

    /**
     * Returns the items of this order, in the sequence they were passed to {@link #place}.
     *
     * @return an unmodifiable list of the items; never empty
     */
    public List<OrderItem> getItems() {
        return items;
    }

    /**
     * Returns where this order is in its lifecycle.
     *
     * @return the current status
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Confirms this order, moving it from {@link OrderStatus#PENDING} to {@link OrderStatus#CONFIRMED}.
     *
     * @throws IllegalStateException if this order is not pending: it is already confirmed, or it was cancelled
     */
    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Order status must be PENDING to confirm");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    /**
     * Cancels this order, moving it to {@link OrderStatus#CANCELLED}. Both pending and confirmed orders can be
     * cancelled.
     *
     * @throws IllegalStateException if this order is already cancelled
     */
    public void cancel() {
        if (status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order was already cancelled");
        }
        this.status = OrderStatus.CANCELLED;
    }

    /**
     * Returns the price of this order: the sum of its items' totals.
     *
     * @return a new {@code Money} holding the total, in the currency of the order's items
     */
    public Money total() {
        Money result = new Money(BigDecimal.ZERO, items.getFirst().unitPrice().currency());

        for (OrderItem item : items) {
            result = result.add(item.total());
        }

        return result;
    }
}
