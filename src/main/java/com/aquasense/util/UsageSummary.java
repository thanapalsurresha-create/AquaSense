package com.aquasense.util;
import com.aquasense.model.*;
import java.time.*;
import java.util.*;
/** Single source of truth shared by dashboard and reports. */
public final class UsageSummary {
    public final YearMonth month;
    public final UsageAnalyzer.MonthSoFar period;
    public final boolean current;
    public final double previous, fullUsage, tiered, fullBill, change;
    public final TariffSchedule schedule;
    public final String previousSource, state;
    public UsageSummary(List<MeterReading> readings, User user, YearMonth month, TariffSchedule schedule) {
        this(readings,user,month,schedule,LocalDate.now());
    }
    public UsageSummary(List<MeterReading> readings,User user,YearMonth month,TariffSchedule schedule,LocalDate today) {
        this.month=month; this.schedule=schedule; this.state=user.getState();
        List<MeterReading> owned=new ArrayList<>();
        for(MeterReading r:readings) if(r.getUserId()==user.getUserId()) owned.add(r);
        readings=owned;
        current=month.equals(YearMonth.from(today));
        period=UsageAnalyzer.usageSoFar(readings,month,today);
        UsageAnalyzer.MonthSoFar prev=UsageAnalyzer.usageSoFar(readings,month.minusMonths(1),today);
        if (prev.complete(month.minusMonths(1))) {
            previous=prev.usage; previousSource=prev.apportioned ? "estimated allocation" : "meter readings";
        } else if (month.minusMonths(1).equals(user.getBaselineMonth())) {
            previous=user.getBaselineUsage(); previousSource="user-entered monthly usage";
        } else { previous=Double.NaN; previousSource="unavailable"; }
        fullUsage=current ? BillCalculator.projectMonthEnd(period.usage,period.daysCounted,month.lengthOfMonth())
            : period.complete(month) ? period.usage : Double.NaN;
        tiered=schedule==null ? Double.NaN : BillCalculator.calculateBill(period.usage,schedule.rates);
        fullBill=schedule==null ? Double.NaN : BillCalculator.applyMinimumCharge(BillCalculator.calculateBill(fullUsage,schedule.rates),schedule.minimum);
        change=BillCalculator.percentChange(fullUsage,previous);
    }
    public static String fmt(double value, String unit) {
        return Double.isFinite(value) ? String.format(Locale.US,"%.2f %s",value,unit).trim() : "N/A";
    }
    public static String money(double value) { return Double.isFinite(value) ? String.format(Locale.US,"RM %.2f",value) : "N/A"; }
    public String projectionExplanation() {
        if (!period.available()) return "No measurable usage for "+month+"; add two dated readings.";
        if (!current) return period.complete(month) ? "Full calendar month covered: "+fmt(fullUsage,"m³") : "Incomplete historical month; full-month total is N/A.";
        return fmt(period.usage,"m³")+" / "+period.daysCounted+" covered day(s) × "+month.lengthOfMonth()+" days = "+fmt(fullUsage,"m³")+" (estimate).";
    }
    public String comparisonExplanation() {
        return "Compared with "+month.minusMonths(1)+": "+fmt(previous,"m³")+" ("+previousSource+"). "
            +(Double.isFinite(change) ? "Change = (new − previous) / previous × 100 = "+fmt(change,"%") : "Percentage unavailable without a positive comparable baseline.");
    }
    public String billNote() {
        return schedule==null ? "No published tariff for this state/month" : state+" tariff from "+schedule.effectiveMonth+"; minimum "+money(schedule.minimum);
    }
}
