package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class WorkOrderMaterialSaveRequest {

    @NotNull(message = "workOrderId不能为空")
    private Long workOrderId;
    @NotBlank(message = "materialName不能为空")
    private String materialName;
    @NotNull(message = "quantity不能为空")
    @DecimalMin(value = "0.01", message = "quantity必须大于0")
    private BigDecimal quantity;
    @NotBlank(message = "unit不能为空")
    private String unit;
    private String remark;

    public Long getWorkOrderId() { return workOrderId; }
    public void setWorkOrderId(Long workOrderId) { this.workOrderId = workOrderId; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}