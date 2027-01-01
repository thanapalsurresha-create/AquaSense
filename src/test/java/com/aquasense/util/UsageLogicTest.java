package com.aquasense.util;
import com.aquasense.model.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UsageLogicTest {
    static final LocalDate TODAY=LocalDate.of(2027,1,10);
    static MeterReading r(String date,double value) {return new MeterReading(0,2,LocalDate.parse(date),value,"");}
    static List<TariffRate> rates(){return Arrays.asList(new TariffRate(1,"Melaka",0,20.0,.94),new TariffRate(2,"Melaka",20,35.0,1.69),new TariffRate(3,"Melaka",35,null,2.26));}
    static TariffSchedule schedule(){return new TariffSchedule(YearMonth.of(2025,8),9.4,rates());}
    static User user(){return new User(2,"Test","test@example.com","","HOUSEHOLD",4,"Melaka",23);}
    @Test void firstReadingIsNotConsumption(){
        assertFalse(UsageAnalyzer.usageSoFar(Arrays.asList(r("2027-01-04",1200)),YearMonth.of(2027,1),TODAY).available());
    }
    @Test void twoReadingsInSameMonth(){
        UsageAnalyzer.MonthSoFar x=UsageAnalyzer.usageSoFar(Arrays.asList(r("2027-01-03",1200),r("2027-01-07",1204)),YearMonth.of(2027,1),TODAY);
        assertEquals(4,x.usage,1e-9);assertEquals(4,x.daysCounted);assertFalse(x.complete(YearMonth.of(2027,1)));
    }
    @Test void splitAcrossMonthsConservesTotal(){
        List<MeterReading> readings=Arrays.asList(r("2026-12-29",100),r("2027-01-04",112));
        UsageAnalyzer.MonthSoFar dec=UsageAnalyzer.usageSoFar(readings,YearMonth.of(2026,12),TODAY);
        UsageAnalyzer.MonthSoFar jan=UsageAnalyzer.usageSoFar(readings,YearMonth.of(2027,1),TODAY);
        assertEquals(4,dec.usage,1e-9);assertEquals(8,jan.usage,1e-9);assertTrue(dec.apportioned);assertEquals(12,dec.usage+jan.usage,1e-9);
    }
    @Test void zeroIsKnownButMissingIsNan(){
        List<MeterReading> readings=Arrays.asList(r("2026-12-31",100),r("2027-01-04",100));
        UsageSummary x=new UsageSummary(readings,user(),YearMonth.of(2027,1),schedule(),TODAY);
        assertEquals(0,x.period.usage);assertEquals(9.4,x.fullBill,1e-9);
        assertTrue(Double.isNaN(new UsageSummary(Collections.emptyList(),user(),YearMonth.of(2027,1),schedule(),TODAY).fullBill));
    }
    @Test void partialHistoricalBillIsUnknown(){
        UsageSummary x=new UsageSummary(Arrays.asList(r("2026-12-01",120),r("2026-12-04",124)),user(),YearMonth.of(2026,12),schedule(),TODAY);
        assertEquals(4,x.period.usage);assertTrue(Double.isNaN(x.fullBill));
    }
    @Test void previousBaselineOnlyForMatchingMonth(){
        User u=user();u.setBaselineMonth(YearMonth.of(2026,11));
        assertTrue(Double.isNaN(new UsageSummary(Collections.emptyList(),u,YearMonth.of(2027,1),schedule(),TODAY).previous));
        assertEquals(23,new UsageSummary(Collections.emptyList(),u,YearMonth.of(2026,12),schedule(),TODAY).previous);
    }
    @Test void fullMonthMeasuredDataOverridesBaseline(){
        User u=user();u.setBaselineMonth(YearMonth.of(2026,12));
        List<MeterReading> readings=Arrays.asList(r("2026-11-30",100),r("2026-12-31",125),r("2027-01-04",129));
        UsageSummary x=new UsageSummary(readings,u,YearMonth.of(2027,1),schedule(),TODAY);
        assertEquals(25,x.previous);assertEquals(31,x.fullUsage);assertEquals(37.39,x.fullBill,1e-9);
    }
    @Test void unpublishedTariffDoesNotFallback(){
        UsageSummary x=new UsageSummary(Arrays.asList(r("2026-12-31",100),r("2027-01-04",104)),user(),YearMonth.of(2027,1),null,TODAY);
        assertTrue(Double.isNaN(x.fullBill));assertEquals(4,x.period.usage);
    }
    @Test void tariffGapRejected(){
        assertFalse(BillCalculator.isCompleteTariff(Arrays.asList(new TariffRate(1,"X",0,20.0,1),new TariffRate(2,"X",21,null,2))));
        assertTrue(Double.isNaN(BillCalculator.calculateBill(5,Collections.emptyList())));
    }
    @Test void futureReadingExcluded(){
        assertFalse(UsageAnalyzer.usageSoFar(Arrays.asList(r("2027-01-01",100),r("2027-01-11",120)),YearMonth.of(2027,1),TODAY).available());
    }
    @Test void chartAndPdfGenerateWithMissingData() throws Exception {
        Map<String,Double> data=new LinkedHashMap<>(); data.put("Dec",null);data.put("Jan",4.0);
        assertNotNull(ChartGenerator.createBarChart(data).createBufferedImage(800,400));
        java.io.File f=java.io.File.createTempFile("aquasense-test",".pdf");
        try {PDFReportGenerator.generateReport(f,"Test user","Melaka",new UsageSummary(Collections.emptyList(),user(),YearMonth.of(2027,1),null,TODAY));
            assertTrue(f.length()>100); }finally{f.delete();}
    }
}
