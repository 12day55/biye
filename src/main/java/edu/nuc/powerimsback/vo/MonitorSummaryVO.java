package edu.nuc.powerimsback.vo;

import java.math.BigDecimal;

public class MonitorSummaryVO {

    private BigDecimal unitLoad;
    private BigDecimal totalGeneration;
    private Long runDays;
    private Long openAlarms;
    private Long runningDevices;

    public BigDecimal getUnitLoad() { return unitLoad; }
    public void setUnitLoad(BigDecimal unitLoad) { this.unitLoad = unitLoad; }
    public BigDecimal getTotalGeneration() { return totalGeneration; }
    public void setTotalGeneration(BigDecimal totalGeneration) { this.totalGeneration = totalGeneration; }
    public Long getRunDays() { return runDays; }
    public void setRunDays(Long runDays) { this.runDays = runDays; }
    public Long getOpenAlarms() { return openAlarms; }
    public void setOpenAlarms(Long openAlarms) { this.openAlarms = openAlarms; }
    public Long getRunningDevices() { return runningDevices; }
    public void setRunningDevices(Long runningDevices) { this.runningDevices = runningDevices; }
}