package edu.nuc.powerimsback.vo;

import java.util.ArrayList;
import java.util.List;

public class MenuTreeVO {

    private Long id;
    private String path;
    private String name;
    private String component;
    private MenuMetaVO meta;
    private List<MenuTreeVO> children = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    public MenuMetaVO getMeta() { return meta; }
    public void setMeta(MenuMetaVO meta) { this.meta = meta; }
    public List<MenuTreeVO> getChildren() { return children; }
    public void setChildren(List<MenuTreeVO> children) { this.children = children; }
}
