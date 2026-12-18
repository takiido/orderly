package com.orderly.app.order.api;

import com.orderly.app.order.domain.Money;

public record MoneyResponse(String amount, String currency) {
    static MoneyResponse from(Money money) {
        return new MoneyResponse(money.amount().toPlainString(), money.currency().getCurrencyCode());
    }
}
