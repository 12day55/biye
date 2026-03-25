package edu.nuc.powerimsback.vo;

import java.time.LocalDateTime;

public class WorkOrderProgressPageItemVO {

    private Long id;
    private Long workOrderId;
    private String workOrderNo;
    private String progressDesc;
    private String measureDesc;
    private String causeDesc;
    private String operatorName;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkOrderId() { return workOrderId; }
    public void setWorkOrderId(Long workOrderId) { this.workOrderId = workOrderId; }
    public String getWorkOrderNo() { return workOrderNo; }
    public void setWorkOrderNo(String workOrderNo) { this.workOrderNo = workOrderNo; }
    public String getProgressDesc() { return progressDesc; }
    public void setProgressDesc(String progressDesc) { this.progressDesc = progressDesc; }
    public String getMeasureDesc() { return measureDesc; }
    public void setMeasureDesc(String measureDesc) { this.measureDesc = measureDesc; }
    public String getCauseDesc() { return causeDesc; }
    public void setCauseDesc(String causeDesc) { this.causeDesc = causeDesc; }
    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}