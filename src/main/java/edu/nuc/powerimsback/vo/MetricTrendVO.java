package edu.nuc.powerimsback.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MetricTrendVO {

    private LocalDateTime metricTime;
    private BigDecimal loadValue;
    private BigDecimal voltage;
    private BigDecimal boilerTemp;
    private BigDecimal steamPressure;
    private BigDecimal totalGeneration;

    public LocalDateTime getMetricTime() { return metricTime; }
    public void setMetricTime(LocalDateTime metricTime) { this.metricTime = metricTime; }
    public BigDecimal getLoadValue() { return loadValue; }
    public void setLoadValue(BigDecimal loadValue) { this.loadValue = loadValue; }
    public BigDecimal getVoltage() { return voltage; }
    public void setVoltage(BigDecimal voltage) { this.voltage = voltage; }
    public BigDecimal getBoilerTemp() { return boilerTemp; }
    public void setBoilerTemp(BigDecimal boilerTemp) { this.boilerTemp = boilerTemp; }
    public BigDecimal getSteamPressure() { return steamPressure; }
    public void setSteamPressure(BigDecimal steamPressure) { this.steamPressure = steamPressure; }
    public BigDecimal getTotalGeneration() { return totalGeneration; }
    public void setTotalGeneration(BigDecimal totalGeneration) { this.totalGeneration = totalGeneration; }
}