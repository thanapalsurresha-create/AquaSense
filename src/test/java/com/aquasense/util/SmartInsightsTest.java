package com.aquasense.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aquasense.model.MeterReading;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SmartInsightsTest {

    private static MeterReading reading(String date, double value) {
        MeterReading r = new MeterReading();
        r.setReadingDate(LocalDate.parse(date));
        r.setReadingValue(value);
        return r;
    }

    @Test
    void litresPerPerson_30m3_4people_29days() {
        assertEquals(258.6, SmartInsights.litresPerPersonPerDay(30, 4, 29), 0.1);
    }

    @Test
    void reminder_after_more_than_7_days() {
        List<MeterReading> list = new ArrayList<>();
        list.add(reading("2026-12-03", 1274));
        assertTrue(SmartInsights.needsReminder(list, LocalDate.parse("2026-12-31")));
        assertFalse(SmartInsights.needsReminder(list, LocalDate.parse("2026-12-08")));
    }

    @Test
    void leak_when_daily_use_jumps() {
        List<MeterReading> list = new ArrayList<>();
        list.add(reading("2026-10-31", 1247));
        list.add(reading("2026-11-30", 1270));   // about 0.77 m3/day
        list.add(reading("2026-12-03", 1280));   // 3.3 m3/day -> jump
        assertTrue(SmartInsights.leakCheck(list).possibleLeak);
    }

    @Test
    void no_leak_for_normal_use() {
        List<MeterReading> list = new ArrayList<>();
        list.add(reading("2026-10-31", 1247));
        list.add(reading("2026-11-30", 1270));
        list.add(reading("2026-12-03", 1274));   // 1.3 m3/day, under 2x usual
        assertFalse(SmartInsights.leakCheck(list).possibleLeak);
    }
}
