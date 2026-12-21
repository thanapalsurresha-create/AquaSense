package com.aquasense.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aquasense.model.TariffRate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for BillCalculator rules. */
class BillCalculatorTest {

    private List<TariffRate> melakaRates() {
        return new ArrayList<>();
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

    @Test
    void noUsage_returnsZero() {
        assertEquals(0, BillCalculator.calculateBill(0, melakaRates()), 0.001);
    }
}
