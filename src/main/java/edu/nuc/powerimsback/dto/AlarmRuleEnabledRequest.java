package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotNull;

public class AlarmRuleEnabledRequest {

    @NotNull(message = "enabled不能为空")
    private Boolean enabled;

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}