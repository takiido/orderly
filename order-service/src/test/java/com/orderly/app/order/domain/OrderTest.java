package com.orderly.app.order.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

public class OrderTest {
    private static final UUID TEST_CUSTOMER_ID = UUID.randomUUID();
    private static final Currency CAD = Currency.getInstance("CAD");
    private static final Currency JPY = Currency.getInstance("JPY");
    private static final Money TEST_MONEY_CAD = new Money(new BigDecimal("10.00"), CAD);
    private static final Money TEST_MONEY_JPY = new Money(new BigDecimal("10.00"), JPY);
    private static final List<OrderItem> TEST_ITEMS = List.of(
            new OrderItem(UUID.randomUUID(), 1, TEST_MONEY_CAD),
            new OrderItem(UUID.randomUUID(), 2, TEST_MONEY_CAD),
            new OrderItem(UUID.randomUUID(), 3, TEST_MONEY_CAD));

    @Test
    void place() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);

        assertNotNull(testOrder.getOrderId());
        assertEquals(TEST_CUSTOMER_ID, testOrder.getCustomerId());
        assertEquals(TEST_ITEMS, testOrder.getItems());
        assertEquals(OrderStatus.PENDING, testOrder.getStatus());
    }

    @Test
    void nullCustomerId() {
        assertThrows(NullPointerException.class, () -> Order.place(null, TEST_ITEMS));
    }

    @Test
    void nullItems() {
        assertThrows(NullPointerException.class, () -> Order.place(TEST_CUSTOMER_ID, null));
    }

    @Test
    void emptyItems() {
        assertThrows(IllegalArgumentException.class, () -> Order.place(TEST_CUSTOMER_ID, List.of()));
    }

    @Test
    void mixedCurrencies() {
        OrderItem cadItem = new OrderItem(UUID.randomUUID(), 1, TEST_MONEY_CAD);
        OrderItem jpyItem = new OrderItem(UUID.randomUUID(), 2, TEST_MONEY_JPY);
        List<OrderItem> mixedOrderItems = List.of(cadItem, jpyItem);

        assertThrows(IllegalArgumentException.class, () -> Order.place(TEST_CUSTOMER_ID, mixedOrderItems));
    }

    @Test
    void total() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);
        Money expectedTotal = new Money(new BigDecimal("60.00"), CAD);

        assertEquals(expectedTotal, testOrder.total());
    }

    @Test
    void updateOrderItems() {
        List<OrderItem> listToUpdate = new ArrayList<>(TEST_ITEMS);
        Order testOrder = Order.place(TEST_CUSTOMER_ID, listToUpdate);
        listToUpdate.removeLast();

        assertEquals(TEST_ITEMS, testOrder.getItems());
    }

    @Test
    void addOrderItem() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);
        OrderItem itemToAdd = new OrderItem(UUID.randomUUID(), 1, TEST_MONEY_CAD);

        assertThrows(
                UnsupportedOperationException.class, () -> testOrder.getItems().add(itemToAdd));
    }

    @Test
    void confirm() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);
        testOrder.confirm();

        assertEquals(OrderStatus.CONFIRMED, testOrder.getStatus());
    }

    @Test
    void confirmAfterCancel() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);
        testOrder.cancel();

        assertThrows(IllegalStateException.class, testOrder::confirm);
    }

    @Test
    void confirmAfterConfirm() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);
        testOrder.confirm();

        assertThrows(IllegalStateException.class, testOrder::confirm);
    }

    @Test
    void cancel() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);
        testOrder.cancel();

        assertEquals(OrderStatus.CANCELLED, testOrder.getStatus());
    }

    @Test
    void cancelAfterConfirm() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);
        testOrder.confirm();
        testOrder.cancel();

        assertEquals(OrderStatus.CANCELLED, testOrder.getStatus());
    }

    @Test
    void cancelAfterCancel() {
        Order testOrder = Order.place(TEST_CUSTOMER_ID, TEST_ITEMS);

        testOrder.cancel();
        assertThrows(IllegalStateException.class, testOrder::cancel);
    }
}
