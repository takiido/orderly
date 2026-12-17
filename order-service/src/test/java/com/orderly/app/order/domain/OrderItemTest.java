package com.orderly.app.order.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class OrderItemTest {
    private static final UUID TEST_ID = UUID.randomUUID();
    private static final Money TEST_MONEY = new Money(new BigDecimal("10.00"), Currency.getInstance("CAD"));
    private static final int TEST_QUANTITY = 100;
    
    @Test
    void storesOrderItem() {
        OrderItem testItem = new OrderItem(TEST_ID, TEST_QUANTITY, TEST_MONEY);
        
        assertEquals(TEST_ID, testItem.productId());
        assertEquals(TEST_QUANTITY, testItem.quantity());
        assertEquals(TEST_MONEY, testItem.unitPrice());
    }

    @Test
    void nullProductId() {
        assertThrows(NullPointerException.class, () -> new OrderItem(null, TEST_QUANTITY, TEST_MONEY));
    }

    @Test
    void nullUnitPrice() {
        assertThrows(NullPointerException.class, () -> new OrderItem(TEST_ID, TEST_QUANTITY, null));
    }

    @Test
    void zeroQuantity() {
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(TEST_ID, 0, TEST_MONEY));
    }

    @Test
    void negativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(TEST_ID, -1, TEST_MONEY));
    }
    
    @Test
    void total() {
        OrderItem testItem = new OrderItem(TEST_ID, TEST_QUANTITY, TEST_MONEY);
        Money expected =  new Money(new BigDecimal("1000.00"), Currency.getInstance("CAD"));
        
        assertEquals(expected, testItem.total());
    }
}
