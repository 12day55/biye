package edu.nuc.powerimsback.entity;

public class TicketWorkDetail {

    private Long id;
    private Long ticketId;
    private Long responsibleId;
    private Long permitterId;
    private String safetyMeasures;
    private String extraJson;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public Long getResponsibleId() { return responsibleId; }
    public void setResponsibleId(Long responsibleId) { this.responsibleId = responsibleId; }
    public Long getPermitterId() { return permitterId; }
    public void setPermitterId(Long permitterId) { this.permitterId = permitterId; }
    public String getSafetyMeasures() { return safetyMeasures; }
    public void setSafetyMeasures(String safetyMeasures) { this.safetyMeasures = safetyMeasures; }
    public String getExtraJson() { return extraJson; }
    public void setExtraJson(String extraJson) { this.extraJson = extraJson; }
}