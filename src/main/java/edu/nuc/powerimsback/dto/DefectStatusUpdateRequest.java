package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class DefectStatusUpdateRequest {

    @NotBlank(message = "status不能为空")
    private String status;
    private String opinion;
    private String assignRemark;
    private String assignerName;
    private String workerName;
    private LocalDateTime planFinishTime;
    private String closeRemark;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOpinion() { return opinion; }
    public void setOpinion(String opinion) { this.opinion = opinion; }
    public String getAssignRemark() { return assignRemark; }
    public void setAssignRemark(String assignRemark) { this.assignRemark = assignRemark; }
    public String getAssignerName() { return assignerName; }
    public void setAssignerName(String assignerName) { this.assignerName = assignerName; }
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public LocalDateTime getPlanFinishTime() { return planFinishTime; }
    public void setPlanFinishTime(LocalDateTime planFinishTime) { this.planFinishTime = planFinishTime; }
    public String getCloseRemark() { return closeRemark; }
    public void setCloseRemark(String closeRemark) { this.closeRemark = closeRemark; }
}