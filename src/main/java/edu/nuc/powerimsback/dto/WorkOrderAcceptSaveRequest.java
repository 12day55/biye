package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class WorkOrderAcceptSaveRequest {

    @NotNull(message = "workOrderId不能为空")
    private Long workOrderId;
    @NotBlank(message = "acceptResult不能为空")
    private String acceptResult;
    private Integer score;
    private String comment;

    public Long getWorkOrderId() { return workOrderId; }
    public void setWorkOrderId(Long workOrderId) { this.workOrderId = workOrderId; }
    public String getAcceptResult() { return acceptResult; }
    public void setAcceptResult(String acceptResult) { this.acceptResult = acceptResult; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}