package com.aquasense.util;
import java.time.*;
import java.util.*;
import com.aquasense.model.MeterReading;
/** Include missing months between the earliest known observation and now. */
public final class HistoryPeriods {
    private HistoryPeriods() {}
    public static List<YearMonth> months(List<MeterReading> readings, YearMonth baseline, YearMonth now) {
        YearMonth first=now;
        if(baseline!=null && baseline.isBefore(first)) first=baseline;
        for(MeterReading r:readings) {
            if(r.getReadingDate()==null) continue;
            YearMonth m=YearMonth.from(r.getReadingDate());
            if(m.isBefore(first)) first=m;
        }
        List<YearMonth> result=new ArrayList<>();
        for(YearMonth m=now; !m.isBefore(first);m=m.minusMonths(1)) result.add(m);
        return result;
    }
}
