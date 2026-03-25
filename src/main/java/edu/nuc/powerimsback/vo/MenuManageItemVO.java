package edu.nuc.powerimsback.vo;

import java.util.ArrayList;
import java.util.List;

public class MenuManageItemVO {

    private Long id;
    private Long parentId;
    private String menuType;
    private String title;
    private String name;
    private String path;
    private String component;
    private String icon;
    private String perms;
    private Integer sortNo;
    private Boolean visible;
    private Boolean enabled;
    private List<MenuManageItemVO> children = new ArrayList<MenuManageItemVO>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getMenuType() { return menuType; }
    public void setMenuType(String menuType) { this.menuType = menuType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getPerms() { return perms; }
    public void setPerms(String perms) { this.perms = perms; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public Boolean getVisible() { return visible; }
    public void setVisible(Boolean visible) { this.visible = visible; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public List<MenuManageItemVO> getChildren() { return children; }
    public void setChildren(List<MenuManageItemVO> children) { this.children = children; }
}