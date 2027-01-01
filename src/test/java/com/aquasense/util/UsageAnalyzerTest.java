package com.aquasense.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.aquasense.model.MeterReading;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class UsageAnalyzerTest {

    private static MeterReading r(int id, String date, double value) {
        return new MeterReading(id, 2, LocalDate.parse(date), value, "");
    }

    @Test
    void readingsAtMonthEndGiveExactMonthlyUsage() {
        List<MeterReading> readings = Arrays.asList(
                r(1, "2026-10-31", 1270), r(2, "2026-11-03", 1274),
                r(3, "2026-11-30", 1297), r(4, "2026-12-04", 1303));
        Map<YearMonth, Double> monthly = UsageAnalyzer.monthlyUsage(readings);
        assertEquals(27.0, monthly.get(YearMonth.of(2026, 11)), 0.01);
        assertEquals(6.0, monthly.get(YearMonth.of(2026, 12)), 0.01);

        UsageAnalyzer.MonthSoFar jan = UsageAnalyzer.usageSoFar(readings, YearMonth.of(2026, 12));
        assertEquals(6.0, jan.usage, 0.01);
        assertEquals(4, jan.daysCounted);
    }

    @Test
    void usageAcrossTwoMonthsIsSharedByDay() {
        // 29 m3 over 31 days: November gets 27 days, December gets 4 days
        List<MeterReading> readings = Arrays.asList(
                r(1, "2026-10-31", 1270), r(2, "2026-11-03", 1274), r(3, "2026-12-04", 1303));
        Map<YearMonth, Double> monthly = UsageAnalyzer.monthlyUsage(readings);
        assertEquals(4 + 29.0 * 27 / 31, monthly.get(YearMonth.of(2026, 11)), 0.01);
        assertEquals(29.0 * 4 / 31, monthly.get(YearMonth.of(2026, 12)), 0.01);
    }
}
