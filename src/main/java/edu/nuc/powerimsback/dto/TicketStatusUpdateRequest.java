package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;

public class TicketStatusUpdateRequest {

    @NotBlank(message = "status不能为空")
    private String status;
    private String opinion;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOpinion() { return opinion; }
    public void setOpinion(String opinion) { this.opinion = opinion; }
}