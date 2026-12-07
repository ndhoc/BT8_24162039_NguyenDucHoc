package com.nguyenduchoc.bt8.view;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component("priceFormatter")
public class PriceFormatter {
    public String format(BigDecimal price) {
        if (price == null) {
            return "";
        }
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        boolean wholeAmount = price.remainder(BigDecimal.ONE).signum() == 0;
        format.setMinimumFractionDigits(wholeAmount ? 0 : 2);
        format.setMaximumFractionDigits(wholeAmount ? 0 : 2);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(price);
    }
}
