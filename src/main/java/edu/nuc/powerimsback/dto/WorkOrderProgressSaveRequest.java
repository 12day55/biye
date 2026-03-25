package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class WorkOrderProgressSaveRequest {

    @NotNull(message = "workOrderId不能为空")
    private Long workOrderId;
    @NotBlank(message = "progressDesc不能为空")
    private String progressDesc;
    private String measureDesc;
    private String causeDesc;

    public Long getWorkOrderId() { return workOrderId; }
    public void setWorkOrderId(Long workOrderId) { this.workOrderId = workOrderId; }
    public String getProgressDesc() { return progressDesc; }
    public void setProgressDesc(String progressDesc) { this.progressDesc = progressDesc; }
    public String getMeasureDesc() { return measureDesc; }
    public void setMeasureDesc(String measureDesc) { this.measureDesc = measureDesc; }
    public String getCauseDesc() { return causeDesc; }
    public void setCauseDesc(String causeDesc) { this.causeDesc = causeDesc; }
}