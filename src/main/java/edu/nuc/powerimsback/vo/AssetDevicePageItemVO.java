package edu.nuc.powerimsback.vo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AssetDevicePageItemVO {

    private Long id;
    private String kksCode;
    private String equipmentName;
    private Long categoryId;
    private String categoryName;
    private String modelNumber;
    private String manufacturer;
    private String installLocation;
    private LocalDate commissionDate;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getKksCode() { return kksCode; }
    public void setKksCode(String kksCode) { this.kksCode = kksCode; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getModelNumber() { return modelNumber; }
    public void setModelNumber(String modelNumber) { this.modelNumber = modelNumber; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getInstallLocation() { return installLocation; }
    public void setInstallLocation(String installLocation) { this.installLocation = installLocation; }
    public LocalDate getCommissionDate() { return commissionDate; }
    public void setCommissionDate(LocalDate commissionDate) { this.commissionDate = commissionDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}