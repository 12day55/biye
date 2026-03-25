package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AssetCategorySaveRequest {

    @NotNull(message = "parentId不能为空")
    private Long parentId;
    @NotBlank(message = "categoryName不能为空")
    private String categoryName;
    private Integer orderNum;

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Integer getOrderNum() { return orderNum; }
    public void setOrderNum(Integer orderNum) { this.orderNum = orderNum; }
}