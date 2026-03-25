package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RoleMenuSaveRequest {

    @NotNull(message = "menuIds不能为空")
    private List<Long> menuIds;

    public List<Long> getMenuIds() { return menuIds; }
    public void setMenuIds(List<Long> menuIds) { this.menuIds = menuIds; }
}