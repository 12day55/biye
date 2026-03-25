package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class AlarmRuleSaveRequest {

    @NotBlank(message = "ruleName不能为空")
    private String ruleName;
    private Long equipmentId;
    @NotBlank(message = "metricKey不能为空")
    private String metricKey;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    @NotBlank(message = "level不能为空")
    private String level;
    @NotNull(message = "enabled不能为空")
    private Boolean enabled;
    private String triggerCondition;
    private String responsibleDept;
    private String remark;

    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }
    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    public String getMetricKey() { return metricKey; }
    public void setMetricKey(String metricKey) { this.metricKey = metricKey; }
    public BigDecimal getMinValue() { return minValue; }
    public void setMinValue(BigDecimal minValue) { this.minValue = minValue; }
    public BigDecimal getMaxValue() { return maxValue; }
    public void setMaxValue(BigDecimal maxValue) { this.maxValue = maxValue; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public String getTriggerCondition() { return triggerCondition; }
    public void setTriggerCondition(String triggerCondition) { this.triggerCondition = triggerCondition; }
    public String getResponsibleDept() { return responsibleDept; }
    public void setResponsibleDept(String responsibleDept) { this.responsibleDept = responsibleDept; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}