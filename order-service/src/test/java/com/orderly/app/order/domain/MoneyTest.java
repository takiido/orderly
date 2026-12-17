package com.orderly.app.order.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

public class MoneyTest {
    private static final Currency CAD = Currency.getInstance("CAD");
    private static final Currency JPY = Currency.getInstance("JPY");
    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void storesMoney() {
        Money testMoney = new Money(BigDecimal.valueOf(10), CAD);

        assertEquals(new BigDecimal("10.00"), testMoney.amount());
        assertEquals(CAD, testMoney.currency());
    }

    @Test
    void equalWhenScaleDiffers() {
        assertEquals(new Money(BigDecimal.valueOf(10), CAD), new Money(new BigDecimal("10.00"), CAD));
    }

    @Test
    void roundingCurrencyDecimal() {
        Money testMoney = new Money(new BigDecimal("10.005"), CAD);

        assertEquals(new BigDecimal("10.00"), testMoney.amount());

        testMoney = new Money(new BigDecimal("10.015"), CAD);

        assertEquals(new BigDecimal("10.02"), testMoney.amount());
    }

    @Test
    void currencyWithNoDecimals() {
        Money testMoney = new Money(new BigDecimal("100.4"), JPY);

        assertEquals(new BigDecimal("100"), testMoney.amount());
    }

    @Test
    void zeroAmount() {
        assertEquals(new BigDecimal("0.00"), new Money(BigDecimal.ZERO, CAD).amount());
    }

    @Test
    void nullAmount() {
        assertThrows(NullPointerException.class, () -> new Money(null, CAD));
    }

    @Test
    void nullCurrency() {
        assertThrows(NullPointerException.class, () -> new Money(BigDecimal.ZERO, null));
    }

    @Test
    void negativeAmountRounding() {
        assertThrows(IllegalArgumentException.class, () -> new Money(new BigDecimal("-0.001"), CAD));
    }

    @Test
    void negativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> new Money(new BigDecimal("-1"), CAD));
    }

    @Test
    void addAmount() {
        Money testMoney = new Money(new BigDecimal("10.00"), CAD);
        Money moneyToAdd = new Money(new BigDecimal("5.50"), CAD);
        Money result = testMoney.add(moneyToAdd);

        assertEquals(new BigDecimal("15.50"), result.amount());
        assertEquals(CAD, result.currency());
    }

    @Test
    void addRejectsDifferentCurrency() {
        Money testMoney = new Money(new BigDecimal("10.00"), CAD);
        Money moneyToAdd = new Money(new BigDecimal("10.00"), JPY);

        assertThrows(IllegalArgumentException.class, () -> testMoney.add(moneyToAdd));
    }

    @Test
    void addNullMoney() {
        Money testMoney = new Money(new BigDecimal("10.00"), CAD);

        assertThrows(NullPointerException.class, () -> testMoney.add(null));
    }

    @Test
    void originalValuesNotChanged() {
        Money testMoney = new Money(new BigDecimal("10.00"), CAD);
        Money moneyToAdd = new Money(new BigDecimal("10.00"), CAD);

        testMoney.add(moneyToAdd);

        assertEquals(new BigDecimal("10.00"), testMoney.amount());
        assertEquals(new BigDecimal("10.00"), moneyToAdd.amount());
    }

    @Test
    void multiply() {
        Money testMoney = new Money(new BigDecimal("10.00"), CAD);

        assertEquals(new BigDecimal("30.00"), testMoney.multiply(3).amount());
    }

    @Test
    void multiplyByZero() {
        Money testMoney = new Money(new BigDecimal("10.00"), CAD);

        assertEquals(new BigDecimal("0.00"), testMoney.multiply(0).amount());
    }

    @Test
    void multiplyByNegative() {
        Money testMoney = new Money(new BigDecimal("10.00"), CAD);

        assertThrows(IllegalArgumentException.class, () -> testMoney.multiply(-1));
    }

    @Test
    void sameAmountDifferentCurrencyInequality() {
        Money testMoney1 = new Money(new BigDecimal("10.00"), CAD);
        Money testMoney2 = new Money(new BigDecimal("10.00"), USD);

        assertNotEquals(testMoney1, testMoney2);
    }
}
