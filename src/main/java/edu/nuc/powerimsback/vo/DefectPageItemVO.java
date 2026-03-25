package edu.nuc.powerimsback.vo;

import java.time.LocalDateTime;

public class DefectPageItemVO {

    private Long id;
    private String defectNo;
    private Long equipmentId;
    private String equipmentName;
    private String defectDesc;
    private String locationDesc;
    private String urgencyLevel;
    private String reportUserName;
    private LocalDateTime reportTime;
    private String status;
    private String handleSuggestion;
    private String reviewOpinion;
    private String assignRemark;
    private String closeRemark;
    private String assignerName;
    private String workerName;
    private LocalDateTime planFinishTime;
    private LocalDateTime closeTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDefectNo() { return defectNo; }
    public void setDefectNo(String defectNo) { this.defectNo = defectNo; }
    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }
    public String getDefectDesc() { return defectDesc; }
    public void setDefectDesc(String defectDesc) { this.defectDesc = defectDesc; }
    public String getLocationDesc() { return locationDesc; }
    public void setLocationDesc(String locationDesc) { this.locationDesc = locationDesc; }
    public String getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(String urgencyLevel) { this.urgencyLevel = urgencyLevel; }
    public String getReportUserName() { return reportUserName; }
    public void setReportUserName(String reportUserName) { this.reportUserName = reportUserName; }
    public LocalDateTime getReportTime() { return reportTime; }
    public void setReportTime(LocalDateTime reportTime) { this.reportTime = reportTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getHandleSuggestion() { return handleSuggestion; }
    public void setHandleSuggestion(String handleSuggestion) { this.handleSuggestion = handleSuggestion; }
    public String getReviewOpinion() { return reviewOpinion; }
    public void setReviewOpinion(String reviewOpinion) { this.reviewOpinion = reviewOpinion; }
    public String getAssignRemark() { return assignRemark; }
    public void setAssignRemark(String assignRemark) { this.assignRemark = assignRemark; }
    public String getCloseRemark() { return closeRemark; }
    public void setCloseRemark(String closeRemark) { this.closeRemark = closeRemark; }
    public String getAssignerName() { return assignerName; }
    public void setAssignerName(String assignerName) { this.assignerName = assignerName; }
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public LocalDateTime getPlanFinishTime() { return planFinishTime; }
    public void setPlanFinishTime(LocalDateTime planFinishTime) { this.planFinishTime = planFinishTime; }
    public LocalDateTime getCloseTime() { return closeTime; }
    public void setCloseTime(LocalDateTime closeTime) { this.closeTime = closeTime; }
}