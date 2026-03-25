package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TicketTemplateSaveRequest {

    @NotBlank(message = "templateName不能为空")
    private String templateName;
    @NotBlank(message = "ticketType不能为空")
    private String ticketType;
    @NotNull(message = "enabled不能为空")
    private Boolean enabled;
    @NotBlank(message = "templateJson不能为空")
    private String templateJson;

    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public String getTemplateJson() { return templateJson; }
    public void setTemplateJson(String templateJson) { this.templateJson = templateJson; }
}