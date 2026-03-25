package edu.nuc.powerimsback.vo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DeptTreeVO {

    private Long id;
    private Long parentId;
    private String deptName;
    private String leader;
    private String phone;
    private Integer sortNo;
    private Boolean enabled;
    private LocalDateTime createTime;
    private List<DeptTreeVO> children = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getLeader() { return leader; }
    public void setLeader(String leader) { this.leader = leader; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public List<DeptTreeVO> getChildren() { return children; }
    public void setChildren(List<DeptTreeVO> children) { this.children = children; }
}
