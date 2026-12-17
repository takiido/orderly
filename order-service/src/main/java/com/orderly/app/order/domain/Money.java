package com.orderly.app.order.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * An immutable, non-negative amount of money in a single currency.
 *
 * <p>The amount is rounded to the number of decimal places its currency uses (two for EUR, zero for JPY), using
 * banker's rounding ({@link RoundingMode#HALF_EVEN}). Since every amount in a currency has the same scale, two
 * {@code Money} values are equal when their currencies match and their amounts are numerically equal: 10 and 10.00 US
 * dollars are the same value.
 *
 * @param amount the amount, rounded to the currency's decimal places; must not be negative
 * @param currency the currency the amount is in
 */
public record Money(BigDecimal amount, Currency currency) {
    /**
     * Creates an amount of money, rounding {@code amount} to the decimal places {@code currency} uses.
     *
     * @param amount the amount; must not be negative once rounded
     * @param currency the currency the amount is in
     * @throws NullPointerException if {@code amount} or {@code currency} is {@code null}
     * @throws IllegalArgumentException if {@code amount} is negative after rounding
     */
    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Cannot create Money with negative values");
        }

        // Set amount of decimals a currency uses
        amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.HALF_EVEN);
    }

    /**
     * Returns the sum of this amount and {@code other}. Neither operand is modified.
     *
     * @param other the amount to add; must use the same currency as this amount
     * @return a new {@code Money} holding the sum, in this amount's currency
     * @throws NullPointerException if {@code other} is {@code null}
     * @throws IllegalArgumentException if {@code other} uses a different currency
     */
    public Money add(Money other) {
        Objects.requireNonNull(other, "other");

        if (!other.currency.equals(this.currency)) {
            throw new IllegalArgumentException("Cannot add moneys with different currencies");
        }

        return new Money(amount.add(other.amount), currency);
    }

    /**
     * Returns this amount multiplied by {@code quantity}, for example to price a line item from its unit price. This
     * amount is not modified.
     *
     * @param quantity the number to multiply by; must not be negative. Zero gives a zero amount
     * @return a new {@code Money} holding the product, in this amount's currency
     * @throws IllegalArgumentException if {@code quantity} is negative
     */
    public Money multiply(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must not be negative");
        }

        return new Money(amount.multiply(BigDecimal.valueOf(quantity)), currency);
    }
}
