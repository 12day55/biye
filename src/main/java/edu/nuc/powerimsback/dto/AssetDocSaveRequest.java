package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AssetDocSaveRequest {

    @NotNull(message = "equipmentId不能为空")
    private Long equipmentId;
    @NotBlank(message = "docName不能为空")
    private String docName;
    @NotBlank(message = "docType不能为空")
    private String docType;
    @NotBlank(message = "fileUrl不能为空")
    private String fileUrl;

    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    public String getDocName() { return docName; }
    public void setDocName(String docName) { this.docName = docName; }
    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
}