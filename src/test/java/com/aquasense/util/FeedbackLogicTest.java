package com.aquasense.util;
import com.aquasense.model.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FeedbackLogicTest {
    private final LocalDate today=LocalDate.of(2027,1,10);
    @Test void fullDateAndMonthSearch(){
        assertEquals("2026-12-03",DateInput.normalizeSearch("20261203",today));
        assertEquals("2026-12-03",DateInput.normalizeSearch("3/12/2026",today));
        assertEquals("2026-12",DateInput.normalizeSearch("2026-12",today));
        assertEquals("",DateInput.normalizeSearch("",today));
    }
    @Test void rejectsInvalidSearch(){
        for(String s:Arrays.asList("ABC","12","2026-02-30","2026-13","2027-02","2027-01-11","2026123"))
            assertThrows(IllegalArgumentException.class,()->DateInput.normalizeSearch(s,today),s);
    }
    @Test void meterInputMustMatchDecimal(){
        assertEquals(1026.25,MeterInput.parse("1026.25"));
        assertEquals(0,MeterInput.parse("0"));
        for(String s:Arrays.asList("ABC","-1","1e3","0x1p2","NaN","1.001","100000000"))
            assertThrows(IllegalArgumentException.class,()->MeterInput.parse(s),s);
    }
    @Test void historyIncludesEmptyMonthsAndBaseline(){
        List<MeterReading> r=Arrays.asList(UsageLogicTest.r("2025-11-30",100),UsageLogicTest.r("2026-01-01",101));
        List<YearMonth> months=HistoryPeriods.months(r,YearMonth.of(2025,10),YearMonth.of(2027,1));
        assertEquals(16,months.size());assertEquals(YearMonth.of(2027,1),months.get(0));
        assertEquals(YearMonth.of(2025,10),months.get(15));assertTrue(months.contains(YearMonth.of(2026,12)));
    }
    @Test void householdDataNeverMixed(){
        List<MeterReading> r=Arrays.asList(UsageLogicTest.r("2026-11-30",100),UsageLogicTest.r("2026-12-31",125),UsageLogicTest.r("2027-01-04",129),new MeterReading(4,3,LocalDate.of(2027,1,2),9999,"Other household"));
        UsageSummary x=new UsageSummary(r,UsageLogicTest.user(),YearMonth.of(2027,1),UsageLogicTest.schedule(),today);
        assertEquals(4,x.period.usage); assertEquals(31,x.fullUsage);assertEquals(25,x.previous);
        assertTrue(x.projectionExplanation().contains("4.00 m³ / 4"));
        assertTrue(x.comparisonExplanation().contains("2026-12"));
    }
    @Test void correctionChangesProjectionAndAlert(){
        List<MeterReading> r=new ArrayList<>(Arrays.asList(UsageLogicTest.r("2026-11-30",1100),UsageLogicTest.r("2026-12-31",1125),UsageLogicTest.r("2027-01-04",1133)));
        UsageSummary a=new UsageSummary(r,UsageLogicTest.user(),YearMonth.of(2027,1),UsageLogicTest.schedule(),today);
        assertEquals(62,a.fullUsage);assertEquals(105.17,a.fullBill,0.001);assertTrue(BillCalculator.isHighUsage(a.fullUsage,a.previous));
        r.set(2,UsageLogicTest.r("2027-01-04",1129));
        UsageSummary c=new UsageSummary(r,UsageLogicTest.user(),YearMonth.of(2027,1),UsageLogicTest.schedule(),today);
        assertEquals(31,c.fullUsage);assertEquals(37.39,c.fullBill,0.001);assertFalse(BillCalculator.isHighUsage(c.fullUsage,c.previous));
        r.remove(2);
        assertTrue(Double.isNaN(new UsageSummary(r,UsageLogicTest.user(),YearMonth.of(2027,1),UsageLogicTest.schedule(),today).fullUsage));
    }
    @Test void invalidProjectionDays(){assertTrue(Double.isNaN(BillCalculator.projectMonthEnd(12,32,31)));}
}
