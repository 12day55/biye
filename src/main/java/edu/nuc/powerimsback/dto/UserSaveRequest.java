package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class UserSaveRequest {

    @NotBlank(message = "username不能为空")
    private String username;
    @NotBlank(message = "realName不能为空")
    private String realName;
    private String phone;
    private String email;
    @NotNull(message = "deptId不能为空")
    private Long deptId;
    @NotNull(message = "postId不能为空")
    private Long postId;
    @NotBlank(message = "status不能为空")
    private String status;
    @NotEmpty(message = "roleCodes不能为空")
    private List<String> roleCodes;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<String> getRoleCodes() { return roleCodes; }
    public void setRoleCodes(List<String> roleCodes) { this.roleCodes = roleCodes; }
}