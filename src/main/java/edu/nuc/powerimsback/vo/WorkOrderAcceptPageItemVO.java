package edu.nuc.powerimsback.vo;

import java.time.LocalDateTime;

public class WorkOrderAcceptPageItemVO {

    private Long id;
    private Long workOrderId;
    private String workOrderNo;
    private String accepterName;
    private String acceptResult;
    private Integer score;
    private String comment;
    private LocalDateTime acceptTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkOrderId() { return workOrderId; }
    public void setWorkOrderId(Long workOrderId) { this.workOrderId = workOrderId; }
    public String getWorkOrderNo() { return workOrderNo; }
    public void setWorkOrderNo(String workOrderNo) { this.workOrderNo = workOrderNo; }
    public String getAccepterName() { return accepterName; }
    public void setAccepterName(String accepterName) { this.accepterName = accepterName; }
    public String getAcceptResult() { return acceptResult; }
    public void setAcceptResult(String acceptResult) { this.acceptResult = acceptResult; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getAcceptTime() { return acceptTime; }
    public void setAcceptTime(LocalDateTime acceptTime) { this.acceptTime = acceptTime; }
}