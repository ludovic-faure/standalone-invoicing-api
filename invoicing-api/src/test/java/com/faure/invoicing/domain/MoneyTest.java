package com.faure.invoicing.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
            // énoncé rounding table
            "0.95, 0.95",
            "0.99, 1.00",
            "1.00, 1.00",
            "1.01, 1.05",
            "1.02, 1.05",
            // additional coverage (zero, sub-cent, mid-magnitude remainder)
            "0.00, 0.00",
            "0.01, 0.05",
            "4.08, 4.10"
    })
    void roundsUpToTheNextFiveCents(String input, String expected) {
        assertThat(Money.of(input).roundUpToFiveCents().amount())
                .isEqualByComparingTo(expected);
    }

    @Test
    void padsNarrowerInputToScaleTwo() {
        assertThat(Money.of("1.2").amount()).isEqualByComparingTo("1.20");
        assertThat(Money.of("3").amount()).isEqualByComparingTo("3.00");
    }

    @Test
    void rejectsInputWiderThanScaleTwo() {
        assertThatThrownBy(() -> Money.of("1.234"))
                .isInstanceOf(IllegalArgumentException.class);
    }

}
