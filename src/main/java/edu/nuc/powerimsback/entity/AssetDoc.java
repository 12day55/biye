package edu.nuc.powerimsback.entity;

import java.time.LocalDateTime;

public class AssetDoc {

    private Long id;
    private Long deviceId;
    private String docName;
    private String docType;
    private String version;
    private String fileUrl;
    private Long fileSize;
    private Long uploaderId;
    private LocalDateTime uploadTime;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDeviceId() { return deviceId; }
    public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }
    public String getDocName() { return docName; }
    public void setDocName(String docName) { this.docName = docName; }
    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public Long getUploaderId() { return uploaderId; }
    public void setUploaderId(Long uploaderId) { this.uploaderId = uploaderId; }
    public LocalDateTime getUploadTime() { return uploadTime; }
    public void setUploadTime(LocalDateTime uploadTime) { this.uploadTime = uploadTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}