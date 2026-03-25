package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DefectSaveRequest {

    @NotNull(message = "equipmentId不能为空")
    private Long equipmentId;
    private String locationDesc;
    @NotBlank(message = "urgencyLevel不能为空")
    private String urgencyLevel;
    @NotBlank(message = "status不能为空")
    private String status;
    private String handleSuggestion;
    @NotBlank(message = "defectDesc不能为空")
    private String defectDesc;

    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    public String getLocationDesc() { return locationDesc; }
    public void setLocationDesc(String locationDesc) { this.locationDesc = locationDesc; }
    public String getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(String urgencyLevel) { this.urgencyLevel = urgencyLevel; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getHandleSuggestion() { return handleSuggestion; }
    public void setHandleSuggestion(String handleSuggestion) { this.handleSuggestion = handleSuggestion; }
    public String getDefectDesc() { return defectDesc; }
    public void setDefectDesc(String defectDesc) { this.defectDesc = defectDesc; }
}