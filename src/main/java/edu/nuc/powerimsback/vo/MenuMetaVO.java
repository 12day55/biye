package edu.nuc.powerimsback.vo;

import java.util.List;

public class MenuMetaVO {

    private String title;
    private String icon;
    private Boolean hidden;
    private Boolean keepAlive;
    private List<MenuAuthVO> authList;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Boolean getHidden() { return hidden; }
    public void setHidden(Boolean hidden) { this.hidden = hidden; }
    public Boolean getKeepAlive() { return keepAlive; }
    public void setKeepAlive(Boolean keepAlive) { this.keepAlive = keepAlive; }
    public List<MenuAuthVO> getAuthList() { return authList; }
    public void setAuthList(List<MenuAuthVO> authList) { this.authList = authList; }
}
