package com.nguyenduchoc.bt8;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.nguyenduchoc.bt8.view.PriceFormatter;

class PriceFormatterTests {
    private final PriceFormatter formatter = new PriceFormatter();

    @Test
    void removesZeroCentsButKeepsNonZeroCents() {
        assertThat(formatter.format(new BigDecimal("390000.00"))).isEqualTo("390,000");
        assertThat(formatter.format(new BigDecimal("1200.50"))).isEqualTo("1,200.50");
        assertThat(formatter.format(new BigDecimal("1200.25"))).isEqualTo("1,200.25");
    }
}
