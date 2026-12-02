package com.dongnguyen.saucedemo.pages;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads money amounts from page text. BigDecimal, not double, so 29.99 + 9.99 is exactly 39.98. */
public final class Money {

    private static final Pattern AMOUNT = Pattern.compile("\\$(\\d+(?:\\.\\d{1,2})?)");

    private Money() {
    }

    /** "$29.99", "Item total: $39.98" or "Tax: $3.20" -> 29.99, 39.98, 3.20 */
    public static BigDecimal parse(String text) {
        Matcher m = AMOUNT.matcher(text);
        if (!m.find()) {
            throw new IllegalArgumentException("No $ amount in: '" + text + "'");
        }
        return new BigDecimal(m.group(1));
    }
}
