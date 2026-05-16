package com.faure.invoicing.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount) {

    private static final BigDecimal TWENTY = BigDecimal.valueOf(20);

    public Money {
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Money must be non-negative: " + amount);
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Money requires scale ≤ 2, got " + amount.scale() + " for " + amount);
        }
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static Money of(String value) {
        return new Money(new BigDecimal(value));
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO);
    }

    public Money plus(Money other) {
        return new Money(this.amount.add(other.amount));
    }

    public Money times(int quantity) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(quantity)));
    }

    public Money times(BigDecimal rate) {
        return new Money(this.amount.multiply(rate).setScale(2, RoundingMode.HALF_EVEN));
    }

    /** Rounds up to the next 0.05 increment. */
    public Money roundUpToFiveCents() {
        return new Money(this.amount.multiply(TWENTY)
                .setScale(0, RoundingMode.CEILING)
                .divide(TWENTY, 2, RoundingMode.UNNECESSARY));
    }
}
