package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class AssetDeviceSaveRequest {

    @NotBlank(message = "kksCode不能为空")
    private String kksCode;
    @NotBlank(message = "equipmentName不能为空")
    private String equipmentName;
    @NotNull(message = "categoryId不能为空")
    private Long categoryId;
    private String modelNumber;
    private String manufacturer;
    private String installLocation;
    private LocalDate commissionDate;
    @NotBlank(message = "status不能为空")
    private String status;

    public String getKksCode() { return kksCode; }
    public void setKksCode(String kksCode) { this.kksCode = kksCode; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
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
}