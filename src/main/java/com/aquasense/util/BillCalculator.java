package com.aquasense.util;

import com.aquasense.model.TariffRate;
import java.util.List;

/**
 * Calculation rules for AquaSense:
 *  - tiered (block) water bill
 *  - month-end usage projection
 *  - high-usage alert check
 * All methods are static: they only take numbers in and give numbers back.
 */
public final class BillCalculator {

    /** Melaka domestic minimum charge per month (SAMB tariff from 1 Aug 2025). */
    public static final double MELAKA_MINIMUM_CHARGE = 9.40;

    /** Alert when projected usage is more than 30% above last month. */
    public static final double ALERT_THRESHOLD = 1.30;

    private BillCalculator() {
        // utility class, no objects needed
    }

    /**
     * Tiered bill. Each block charges its own rate only for the m3 inside that block.
     * Example (Melaka, from 1 Aug 2025): 0-20 m3 @ RM0.94, 20-35 m3 @ RM1.69, above 35 m3 @ RM2.26.
     * 25 m3 = 20 x 0.94 + 5 x 1.69 = RM27.25
     */
    public static double calculateBill(double usageM3, List<TariffRate> rates) {
        if (!Double.isFinite(usageM3) || usageM3 < 0 || !isCompleteTariff(rates)) return Double.NaN;
        double bill = 0;
        for (TariffRate rate : rates) {
            double blockStart = rate.getMinUsage();
            double blockEnd = Math.min(usageM3, rate.getUpperLimit());
            if (blockEnd > blockStart) {
                bill += round2((blockEnd - blockStart) * rate.getRatePerM3());
            }
        }
        return round2(bill);
    }

    /**
     * Splits the bill into its blocks so the user can see how it was calculated.
     * Each row: {block name, m3 in this block, rate per m3, amount in RM}.
     */
    public static java.util.List<Object[]> breakdown(double usageM3, List<TariffRate> rates) {
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        if (!Double.isFinite(usageM3) || usageM3 < 0 || !isCompleteTariff(rates)) {
            return rows;
        }
        for (TariffRate rate : rates) {
            double blockStart = rate.getMinUsage();
            double blockEnd = Math.min(Math.max(usageM3, 0), rate.getUpperLimit());
            double m3InBlock = Math.max(0, blockEnd - blockStart);
            String name = rate.getMaxUsage() == null
                    ? String.format("Above %.0f m³", blockStart)
                    : String.format("%.0f - %.0f m³", blockStart, rate.getMaxUsage());
            rows.add(new Object[] {name, round2(m3InBlock), rate.getRatePerM3(),
                                   round2(m3InBlock * rate.getRatePerM3())});
        }
        return rows;
    }

    /** A monthly bill is never lower than the minimum charge. */
    public static double applyMinimumCharge(double bill, double minimumCharge) {
        return Math.max(bill, minimumCharge);
    }

    /**
     * Projects the month-end usage from the usage so far.
     * Example: 4 m3 used in 3 days, 31-day month -> 4 / 3 x 31 = 41.3 m3
     */
    public static double projectMonthEnd(double usageSoFar, long daysCounted, int daysInMonth) {
        if (!Double.isFinite(usageSoFar) || usageSoFar < 0 || daysCounted <= 0 || daysInMonth <= 0 || daysCounted > daysInMonth) return Double.NaN;
        double dailyAverage = usageSoFar / daysCounted;
        return round2(dailyAverage * daysInMonth);
    }

    /** True when the projected usage is more than 30% higher than last month. */
    public static boolean isHighUsage(double projectedUsage, double lastMonthUsage) {
        return lastMonthUsage > 0 && projectedUsage > lastMonthUsage * ALERT_THRESHOLD;
    }

    /** Percentage change from "before" to "after", e.g. 23 -> 41.3 = +79.6%. */
    public static double percentChange(double after, double before) {
        if (!Double.isFinite(before) || !Double.isFinite(after) || before <= 0) return Double.NaN;
        return (after - before) / before * 100;
    }

    public static boolean isCompleteTariff(List<TariffRate> rates) {
        if (rates == null || rates.isEmpty()) return false;
        double next = 0;
        for (int i=0; i<rates.size(); i++) {
            TariffRate r = rates.get(i);
            if (!Double.isFinite(r.getMinUsage()) || r.getMinUsage() != next
                || !Double.isFinite(r.getRatePerM3()) || r.getRatePerM3() < 0) return false;
            if (r.getMaxUsage() == null) return i == rates.size()-1;
            if (!Double.isFinite(r.getMaxUsage()) || r.getMaxUsage() <= next) return false;
            next = r.getMaxUsage();
        }
        return false;
    }

    private static double round2(double value) {
        return java.math.BigDecimal.valueOf(value).setScale(2,java.math.RoundingMode.HALF_UP).doubleValue();
    }
}
