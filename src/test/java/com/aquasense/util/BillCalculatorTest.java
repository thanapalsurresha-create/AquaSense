package com.aquasense.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aquasense.model.TariffRate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for BillCalculator rules, using the sample Melaka tariff. */
class BillCalculatorTest {

    /** Melaka (SAMB, from 1 Aug 2025): 0-20 @ 0.94, 20-35 @ 1.69, 35+ @ 2.26 */
    private List<TariffRate> melakaRates() {
        List<TariffRate> rates = new ArrayList<>();
        rates.add(new TariffRate(1, "Melaka", 0, 20.0, 0.94));
        rates.add(new TariffRate(2, "Melaka", 20, 35.0, 1.69));
        rates.add(new TariffRate(3, "Melaka", 35, null, 2.26));
        return rates;
    }

    @Test
    void bill_firstTierOnly() {
        assertEquals(9.78, BillCalculator.calculateBill(10.4, melakaRates()), 0.001);
    }

    @Test
    void bill_twoTiers() {
        assertEquals(27.25, BillCalculator.calculateBill(25, melakaRates()), 0.001);
    }

    @Test
    void bill_threeTiers() {
        assertEquals(56.13, BillCalculator.calculateBill(40.3, melakaRates()), 0.001);
    }

    @Test
    void bill_dashboardDemoFourM3() {
        assertEquals(3.76, BillCalculator.calculateBill(4, melakaRates()), 0.001);
    }

    @Test
    void minimumCharge_appliesToSmallBill() {
        assertEquals(9.40, BillCalculator.applyMinimumCharge(3.76, BillCalculator.MELAKA_MINIMUM_CHARGE), 0.001);
    }

    @Test
    void noUsage_returnsZero() {
        assertEquals(0, BillCalculator.calculateBill(0, melakaRates()), 0.001);
    }

    @Test
    void projectMonthEnd_fourM3InThreeDays() {
        assertEquals(41.33, BillCalculator.projectMonthEnd(4, 3, 31), 0.01);
    }

    @Test
    void highUsage_trueWhenMoreThan30PercentUp() {
        assertTrue(BillCalculator.isHighUsage(41.3, 23.0));
    }

    @Test
    void highUsage_falseWhenNormal() {
        assertFalse(BillCalculator.isHighUsage(25.0, 23.0));
    }

    @Test
    void percentChange_23To41() {
        assertEquals(79.6, BillCalculator.percentChange(41.3, 23.0), 0.1);
    }
}