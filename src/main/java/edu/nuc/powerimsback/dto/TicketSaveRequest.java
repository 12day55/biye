package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class TicketSaveRequest {

    @NotBlank(message = "ticketType不能为空")
    private String ticketType;
    private String ticketNo;
    private String workPlace;
    private LocalDateTime planStartTime;
    private LocalDateTime planEndTime;
    @NotBlank(message = "status不能为空")
    private String status;
    private String ticketKind;
    private String responsibleName;
    private String permitterName;
    private String teamMembers;
    private String workContent;
    private String safetyMeasures;
    private String taskName;
    private String opType;
    private String operatorName;
    private String guardianName;
    private String dutyManagerName;
    private String stepsSummary;

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }
    public String getTicketNo() { return ticketNo; }
    public void setTicketNo(String ticketNo) { this.ticketNo = ticketNo; }
    public String getWorkPlace() { return workPlace; }
    public void setWorkPlace(String workPlace) { this.workPlace = workPlace; }
    public LocalDateTime getPlanStartTime() { return planStartTime; }
    public void setPlanStartTime(LocalDateTime planStartTime) { this.planStartTime = planStartTime; }
    public LocalDateTime getPlanEndTime() { return planEndTime; }
    public void setPlanEndTime(LocalDateTime planEndTime) { this.planEndTime = planEndTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTicketKind() { return ticketKind; }
    public void setTicketKind(String ticketKind) { this.ticketKind = ticketKind; }
    public String getResponsibleName() { return responsibleName; }
    public void setResponsibleName(String responsibleName) { this.responsibleName = responsibleName; }
    public String getPermitterName() { return permitterName; }
    public void setPermitterName(String permitterName) { this.permitterName = permitterName; }
    public String getTeamMembers() { return teamMembers; }
    public void setTeamMembers(String teamMembers) { this.teamMembers = teamMembers; }
    public String getWorkContent() { return workContent; }
    public void setWorkContent(String workContent) { this.workContent = workContent; }
    public String getSafetyMeasures() { return safetyMeasures; }
    public void setSafetyMeasures(String safetyMeasures) { this.safetyMeasures = safetyMeasures; }
    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }
    public String getOpType() { return opType; }
    public void setOpType(String opType) { this.opType = opType; }
    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public String getGuardianName() { return guardianName; }
    public void setGuardianName(String guardianName) { this.guardianName = guardianName; }
    public String getDutyManagerName() { return dutyManagerName; }
    public void setDutyManagerName(String dutyManagerName) { this.dutyManagerName = dutyManagerName; }
    public String getStepsSummary() { return stepsSummary; }
    public void setStepsSummary(String stepsSummary) { this.stepsSummary = stepsSummary; }
}