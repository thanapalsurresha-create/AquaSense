package com.aquasense.model;

/** One tariff block, e.g. 0–20 m3 at RM x per m3. Matches the "tariff_rates" table. */
public class TariffRate {
    private int tariffId;
    private String state;
    private double minUsage;
    private Double maxUsage;      // null = no upper limit (last block)
    private double ratePerM3;

    public TariffRate() {
    }

    public TariffRate(int tariffId, String state, double minUsage, Double maxUsage, double ratePerM3) {
        this.tariffId = tariffId;
        this.state = state;
        this.minUsage = minUsage;
        this.maxUsage = maxUsage;
        this.ratePerM3 = ratePerM3;
    }

    public int getTariffId() { return tariffId; }
    public void setTariffId(int tariffId) { this.tariffId = tariffId; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public double getMinUsage() { return minUsage; }
    public void setMinUsage(double minUsage) { this.minUsage = minUsage; }

    public Double getMaxUsage() { return maxUsage; }
    public void setMaxUsage(Double maxUsage) { this.maxUsage = maxUsage; }

    public double getRatePerM3() { return ratePerM3; }
    public void setRatePerM3(double ratePerM3) { this.ratePerM3 = ratePerM3; }

    /** Upper limit of this block; returns a very large number if there is no limit. */
    public double getUpperLimit() {
        return (maxUsage == null) ? Double.MAX_VALUE : maxUsage;
    }
}