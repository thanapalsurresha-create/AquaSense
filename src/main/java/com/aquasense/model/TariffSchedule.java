package com.aquasense.model;
import java.time.YearMonth;
import java.util.List;
public final class TariffSchedule {
    public final YearMonth effectiveMonth;
    public final double minimum;
    public final List<TariffRate> rates;
    public TariffSchedule(YearMonth month, double minimum, List<TariffRate> rates) {
        this.effectiveMonth=month; this.minimum=minimum; this.rates=java.util.Collections.unmodifiableList(new java.util.ArrayList<>(rates));
    }
}
