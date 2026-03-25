package edu.nuc.powerimsback.controller;

import edu.nuc.powerimsback.common.ApiResponse;
import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.DeptSaveRequest;
import edu.nuc.powerimsback.dto.DictSaveRequest;
import edu.nuc.powerimsback.dto.MenuSaveRequest;
import edu.nuc.powerimsback.dto.PostSaveRequest;
import edu.nuc.powerimsback.dto.RoleMenuSaveRequest;
import edu.nuc.powerimsback.dto.RoleSaveRequest;
import edu.nuc.powerimsback.dto.UserSaveRequest;
import edu.nuc.powerimsback.entity.SysDict;
import edu.nuc.powerimsback.service.SystemService;
import edu.nuc.powerimsback.support.annotation.AuditLog;
import edu.nuc.powerimsback.vo.DeptTreeVO;
import edu.nuc.powerimsback.vo.LogPageItemVO;
import edu.nuc.powerimsback.vo.MenuManageItemVO;
import edu.nuc.powerimsback.vo.MenuTreeVO;
import edu.nuc.powerimsback.vo.PostPageItemVO;
import edu.nuc.powerimsback.vo.RolePageItemVO;
import edu.nuc.powerimsback.vo.UserPageItemVO;
import io.swagger.v3.oas.annotations.Operation;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    @GetMapping({"/menus", "/menus/tree"})
    @Operation(summary = "获取当前用户菜单树")
    public ApiResponse<List<MenuTreeVO>> menus() {
        return ApiResponse.success(systemService.getCurrentUserMenus());
    }

    @GetMapping("/menu-items/tree")
    @Operation(summary = "获取菜单管理树")
    public ApiResponse<List<MenuManageItemVO>> menuItems() {
        return ApiResponse.success(systemService.getMenuManageTree());
    }

    @PostMapping("/menu-items")
    @AuditLog(module = "系统设置", businessType = "CREATE_MENU")
    public ApiResponse<Long> createMenu(@Valid @RequestBody MenuSaveRequest request) {
        return ApiResponse.success(systemService.createMenu(request));
    }

    @PutMapping("/menu-items/{id}")
    @AuditLog(module = "系统设置", businessType = "UPDATE_MENU")
    public ApiResponse<Boolean> updateMenu(@PathVariable Long id, @Valid @RequestBody MenuSaveRequest request) {
        return ApiResponse.success(systemService.updateMenu(id, request));
    }

    @GetMapping("/roles/{id}/menu-ids")
    @Operation(summary = "获取角色菜单ID列表")
    public ApiResponse<List<Long>> roleMenuIds(@PathVariable Long id) {
        return ApiResponse.success(systemService.getRoleMenuIds(id));
    }

    @PutMapping("/roles/{id}/menu-ids")
    @SaCheckPermission("system:role:permission")
    @AuditLog(module = "系统设置", businessType = "SAVE_ROLE_MENUS")
    public ApiResponse<Boolean> saveRoleMenuIds(@PathVariable Long id, @Valid @RequestBody RoleMenuSaveRequest request) {
        return ApiResponse.success(systemService.saveRoleMenus(id, request));
    }

    @GetMapping("/depts/tree")
    @Operation(summary = "获取部门树")
    public ApiResponse<List<DeptTreeVO>> departments() {
        return ApiResponse.success(systemService.getDeptTree());
    }

    @PostMapping("/depts")
    @AuditLog(module = "系统设置", businessType = "CREATE_DEPT")
    public ApiResponse<Long> createDept(@Valid @RequestBody DeptSaveRequest request) {
        return ApiResponse.success(systemService.createDept(request));
    }

    @PutMapping("/depts/{id}")
    @AuditLog(module = "系统设置", businessType = "UPDATE_DEPT")
    public ApiResponse<Boolean> updateDept(@PathVariable Long id, @Valid @RequestBody DeptSaveRequest request) {
        return ApiResponse.success(systemService.updateDept(id, request));
    }

    @GetMapping("/dicts")
    @Operation(summary = "获取字典分页")
    public ApiResponse<PageResponse<SysDict>> dictionaries(@RequestParam(defaultValue = "1") long current,
                                                           @RequestParam(defaultValue = "20") long size,
                                                           @RequestParam(required = false) String dictType,
                                                           @RequestParam(required = false) String dictLabel,
                                                           @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.success(systemService.getDictPage(current, size, dictType, dictLabel, enabled));
    }

    @PostMapping("/dicts")
    @AuditLog(module = "系统设置", businessType = "CREATE_DICT")
    public ApiResponse<Long> createDict(@Valid @RequestBody DictSaveRequest request) {
        return ApiResponse.success(systemService.createDict(request));
    }

    @PutMapping("/dicts/{id}")
    @AuditLog(module = "系统设置", businessType = "UPDATE_DICT")
    public ApiResponse<Boolean> updateDict(@PathVariable Long id, @Valid @RequestBody DictSaveRequest request) {
        return ApiResponse.success(systemService.updateDict(id, request));
    }

    @GetMapping("/users")
    @Operation(summary = "获取用户分页")
    public ApiResponse<PageResponse<UserPageItemVO>> users(@RequestParam(defaultValue = "1") long current,
                                                           @RequestParam(defaultValue = "20") long size,
                                                           @RequestParam(required = false) String userName,
                                                           @RequestParam(required = false) String userPhone,
                                                           @RequestParam(required = false) String userEmail,
                                                           @RequestParam(required = false) String status) {
        return ApiResponse.success(systemService.getUserPage(current, size, userName, userPhone, userEmail, status));
    }

    @PostMapping("/users")
    @SaCheckPermission("system:user:add")
    @AuditLog(module = "系统设置", businessType = "CREATE_USER")
    public ApiResponse<Long> createUser(@Valid @RequestBody UserSaveRequest request) {
        return ApiResponse.success(systemService.createUser(request));
    }

    @PutMapping("/users/{id}")
    @SaCheckPermission("system:user:edit")
    @AuditLog(module = "系统设置", businessType = "UPDATE_USER")
    public ApiResponse<Boolean> updateUser(@PathVariable Long id, @Valid @RequestBody UserSaveRequest request) {
        return ApiResponse.success(systemService.updateUser(id, request));
    }

    @PatchMapping("/users/{id}/toggle-status")
    @SaCheckPermission("system:user:disable")
    @AuditLog(module = "系统设置", businessType = "TOGGLE_USER_STATUS")
    public ApiResponse<Boolean> toggleUserStatus(@PathVariable Long id) {
        return ApiResponse.success(systemService.toggleUserStatus(id));
    }

    @GetMapping("/roles")
    @Operation(summary = "获取角色分页")
    public ApiResponse<PageResponse<RolePageItemVO>> roles(@RequestParam(defaultValue = "1") long current,
                                                           @RequestParam(defaultValue = "20") long size,
                                                           @RequestParam(required = false) String roleName,
                                                           @RequestParam(required = false) String roleCode,
                                                           @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.success(systemService.getRolePage(current, size, roleName, roleCode, enabled));
    }

    @PostMapping("/roles")
    @AuditLog(module = "系统设置", businessType = "CREATE_ROLE")
    public ApiResponse<Long> createRole(@Valid @RequestBody RoleSaveRequest request) {
        return ApiResponse.success(systemService.createRole(request));
    }

    @PutMapping("/roles/{id}")
    @AuditLog(module = "系统设置", businessType = "UPDATE_ROLE")
    public ApiResponse<Boolean> updateRole(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest request) {
        return ApiResponse.success(systemService.updateRole(id, request));
    }

    @GetMapping("/posts")
    @Operation(summary = "获取岗位分页")
    public ApiResponse<PageResponse<PostPageItemVO>> posts(@RequestParam(defaultValue = "1") long current,
                                                           @RequestParam(defaultValue = "20") long size,
                                                           @RequestParam(required = false) String postName,
                                                           @RequestParam(required = false) String postCode) {
        return ApiResponse.success(systemService.getPostPage(current, size, postName, postCode));
    }

    @PostMapping("/posts")
    @AuditLog(module = "系统设置", businessType = "CREATE_POST")
    public ApiResponse<Long> createPost(@Valid @RequestBody PostSaveRequest request) {
        return ApiResponse.success(systemService.createPost(request));
    }

    @PutMapping("/posts/{id}")
    @AuditLog(module = "系统设置", businessType = "UPDATE_POST")
    public ApiResponse<Boolean> updatePost(@PathVariable Long id, @Valid @RequestBody PostSaveRequest request) {
        return ApiResponse.success(systemService.updatePost(id, request));
    }

    @GetMapping("/logs")
    @Operation(summary = "获取系统日志分页")
    public ApiResponse<PageResponse<LogPageItemVO>> logs(@RequestParam(defaultValue = "1") long current,
                                                         @RequestParam(defaultValue = "20") long size,
                                                         @RequestParam(required = false) String logType,
                                                         @RequestParam(required = false) String userName,
                                                         @RequestParam(required = false) String status) {
        return ApiResponse.success(systemService.getLogPage(current, size, logType, userName, status));
    }
}
