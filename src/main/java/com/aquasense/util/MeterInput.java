package com.aquasense.util;
/** Human-entered cumulative m3, matching the database DECIMAL(10,2). */
public final class MeterInput {
    private MeterInput() {}
    public static double parse(String value) {
        String t=value.trim();
        if (!t.matches("[0-9]+([.][0-9]{1,2})?"))
            throw new IllegalArgumentException("Enter a non-negative meter value with at most two decimals (e.g. 1026.25).");
        java.math.BigDecimal number=new java.math.BigDecimal(t);
        if (number.compareTo(new java.math.BigDecimal("99999999.99"))>0)
            throw new IllegalArgumentException("Meter reading exceeds 99999999.99.");
        return number.doubleValue();
    }
}
