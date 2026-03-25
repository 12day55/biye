package edu.nuc.powerimsback.entity;

import java.time.LocalDateTime;

public class Defect {

    private Long id;
    private String defectNo;
    private Long deviceId;
    private String title;
    private String description;
    private String locationDesc;
    private String handleSuggestion;
    private String reviewOpinion;
    private String assignRemark;
    private String closeRemark;
    private Long discovererId;
    private Long assignerId;
    private Long workerId;
    private LocalDateTime discoverTime;
    private LocalDateTime planFinishTime;
    private LocalDateTime closeTime;
    private String level;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDefectNo() { return defectNo; }
    public void setDefectNo(String defectNo) { this.defectNo = defectNo; }
    public Long getDeviceId() { return deviceId; }
    public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocationDesc() { return locationDesc; }
    public void setLocationDesc(String locationDesc) { this.locationDesc = locationDesc; }
    public String getHandleSuggestion() { return handleSuggestion; }
    public void setHandleSuggestion(String handleSuggestion) { this.handleSuggestion = handleSuggestion; }
    public String getReviewOpinion() { return reviewOpinion; }
    public void setReviewOpinion(String reviewOpinion) { this.reviewOpinion = reviewOpinion; }
    public String getAssignRemark() { return assignRemark; }
    public void setAssignRemark(String assignRemark) { this.assignRemark = assignRemark; }
    public String getCloseRemark() { return closeRemark; }
    public void setCloseRemark(String closeRemark) { this.closeRemark = closeRemark; }
    public Long getDiscovererId() { return discovererId; }
    public void setDiscovererId(Long discovererId) { this.discovererId = discovererId; }
    public Long getAssignerId() { return assignerId; }
    public void setAssignerId(Long assignerId) { this.assignerId = assignerId; }
    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
    public LocalDateTime getDiscoverTime() { return discoverTime; }
    public void setDiscoverTime(LocalDateTime discoverTime) { this.discoverTime = discoverTime; }
    public LocalDateTime getPlanFinishTime() { return planFinishTime; }
    public void setPlanFinishTime(LocalDateTime planFinishTime) { this.planFinishTime = planFinishTime; }
    public LocalDateTime getCloseTime() { return closeTime; }
    public void setCloseTime(LocalDateTime closeTime) { this.closeTime = closeTime; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}