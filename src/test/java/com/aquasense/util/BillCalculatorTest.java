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

    /** Melaka: 0-20 @ 0.80, 20-35 @ 1.40, 35+ @ 1.60 */
    private List<TariffRate> melakaRates() {
        List<TariffRate> rates = new ArrayList<>();
        rates.add(new TariffRate(1, "Melaka", 0, 20.0, 0.80));
        rates.add(new TariffRate(2, "Melaka", 20, 35.0, 1.40));
        rates.add(new TariffRate(3, "Melaka", 35, null, 1.60));
        return rates;
    }

    @Test
    void bill_firstTierOnly() {
        assertEquals(8.32, BillCalculator.calculateBill(10.4, melakaRates()), 0.001);
    }

    @Test
    void bill_twoTiers() {
        assertEquals(23.00, BillCalculator.calculateBill(25, melakaRates()), 0.001);
    }

    @Test
    void bill_threeTiers() {
        assertEquals(45.48, BillCalculator.calculateBill(40.3, melakaRates()), 0.001);
    }

    @Test
    void bill_dashboardDemoFourM3() {
        assertEquals(3.20, BillCalculator.calculateBill(4, melakaRates()), 0.001);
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