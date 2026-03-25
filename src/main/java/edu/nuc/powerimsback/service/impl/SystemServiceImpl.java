package edu.nuc.powerimsback.service.impl;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.DeptSaveRequest;
import edu.nuc.powerimsback.dto.DictSaveRequest;
import edu.nuc.powerimsback.dto.MenuSaveRequest;
import edu.nuc.powerimsback.dto.PostSaveRequest;
import edu.nuc.powerimsback.dto.RoleMenuSaveRequest;
import edu.nuc.powerimsback.dto.RoleSaveRequest;
import edu.nuc.powerimsback.dto.UserSaveRequest;
import edu.nuc.powerimsback.entity.SysDept;
import edu.nuc.powerimsback.entity.SysDict;
import edu.nuc.powerimsback.entity.SysLog;
import edu.nuc.powerimsback.entity.SysMenu;
import edu.nuc.powerimsback.entity.SysPost;
import edu.nuc.powerimsback.entity.SysRole;
import edu.nuc.powerimsback.entity.SysUser;
import edu.nuc.powerimsback.enums.ErrorCode;
import edu.nuc.powerimsback.exception.BusinessException;
import edu.nuc.powerimsback.mapper.DeptMapper;
import edu.nuc.powerimsback.mapper.DictMapper;
import edu.nuc.powerimsback.mapper.MenuMapper;
import edu.nuc.powerimsback.mapper.SysLogMapper;
import edu.nuc.powerimsback.mapper.SystemManageMapper;
import edu.nuc.powerimsback.mapper.UserMapper;
import edu.nuc.powerimsback.service.SystemService;
import edu.nuc.powerimsback.util.SecurityUtils;
import edu.nuc.powerimsback.vo.DeptTreeVO;
import edu.nuc.powerimsback.vo.LogPageItemVO;
import edu.nuc.powerimsback.vo.MenuAuthVO;
import edu.nuc.powerimsback.vo.MenuManageItemVO;
import edu.nuc.powerimsback.vo.MenuMetaVO;
import edu.nuc.powerimsback.vo.MenuTreeVO;
import edu.nuc.powerimsback.vo.PostPageItemVO;
import edu.nuc.powerimsback.vo.RolePageItemVO;
import edu.nuc.powerimsback.vo.UserPageItemRawVO;
import edu.nuc.powerimsback.vo.UserPageItemVO;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SystemServiceImpl implements SystemService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final MenuMapper menuMapper;
    private final DeptMapper deptMapper;
    private final DictMapper dictMapper;
    private final SystemManageMapper systemManageMapper;
    private final SysLogMapper sysLogMapper;
    private final UserMapper userMapper;

    public SystemServiceImpl(MenuMapper menuMapper,
                             DeptMapper deptMapper,
                             DictMapper dictMapper,
                             SystemManageMapper systemManageMapper,
                             SysLogMapper sysLogMapper,
                             UserMapper userMapper) {
        this.menuMapper = menuMapper;
        this.deptMapper = deptMapper;
        this.dictMapper = dictMapper;
        this.systemManageMapper = systemManageMapper;
        this.sysLogMapper = sysLogMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<MenuTreeVO> getCurrentUserMenus() {
        Long userId = SecurityUtils.getLoginUserId();
        List<SysMenu> menus = menuMapper.findMenusByUserId(userId);
        Map<Long, SysMenu> sourceMap = menus.stream().collect(Collectors.toMap(SysMenu::getId, item -> item, (left, right) -> left));
        Map<Long, MenuTreeVO> nodeMap = new HashMap<Long, MenuTreeVO>();
        for (SysMenu menu : menus) {
            if ("BUTTON".equalsIgnoreCase(menu.getMenuType())) {
                continue;
            }
            MenuTreeVO node = new MenuTreeVO();
            node.setId(menu.getId());
            node.setPath(menu.getPath());
            node.setName(menu.getName());
            node.setComponent(menu.getComponent());
            MenuMetaVO meta = new MenuMetaVO();
            meta.setTitle(menu.getTitle());
            meta.setIcon(menu.getIcon());
            meta.setHidden(Boolean.FALSE.equals(menu.getVisible()));
            meta.setKeepAlive(Boolean.TRUE);
            meta.setAuthList(new ArrayList<MenuAuthVO>());
            node.setMeta(meta);
            nodeMap.put(menu.getId(), node);
        }
        for (SysMenu menu : menus) {
            if (!"BUTTON".equalsIgnoreCase(menu.getMenuType()) || !StringUtils.hasText(menu.getPerms())) {
                continue;
            }
            Long parentId = menu.getParentId();
            while (parentId != null && parentId.longValue() != 0L) {
                SysMenu parentMenu = sourceMap.get(parentId);
                if (parentMenu == null) {
                    break;
                }
                if ("MENU".equalsIgnoreCase(parentMenu.getMenuType())) {
                    MenuTreeVO parentNode = nodeMap.get(parentId);
                    if (parentNode != null) {
                        parentNode.getMeta().getAuthList().add(new MenuAuthVO(menu.getTitle(), menu.getPerms()));
                    }
                    break;
                }
                parentId = parentMenu.getParentId();
            }
        }
        List<MenuTreeVO> roots = new ArrayList<MenuTreeVO>();
        for (SysMenu menu : menus) {
            if ("BUTTON".equalsIgnoreCase(menu.getMenuType())) {
                continue;
            }
            MenuTreeVO current = nodeMap.get(menu.getId());
            Long parentId = menu.getParentId();
            if (parentId == null || parentId.longValue() == 0L || !nodeMap.containsKey(parentId)) {
                roots.add(current);
            } else {
                nodeMap.get(parentId).getChildren().add(current);
            }
        }
        deduplicateAuthList(nodeMap);
        sortMenuTree(roots, sourceMap);
        return roots;
    }

    @Override
    public List<MenuManageItemVO> getMenuManageTree() {
        List<SysMenu> menus = systemManageMapper.findAllMenus();
        Map<Long, MenuManageItemVO> nodeMap = new HashMap<Long, MenuManageItemVO>();
        Map<Long, SysMenu> sourceMap = new HashMap<Long, SysMenu>();
        for (SysMenu menu : menus) {
            sourceMap.put(menu.getId(), menu);
            MenuManageItemVO node = new MenuManageItemVO();
            node.setId(menu.getId());
            node.setParentId(menu.getParentId());
            node.setMenuType(menu.getMenuType());
            node.setTitle(menu.getTitle());
            node.setName(menu.getName());
            node.setPath(menu.getPath());
            node.setComponent(menu.getComponent());
            node.setIcon(menu.getIcon());
            node.setPerms(menu.getPerms());
            node.setSortNo(menu.getSortNo());
            node.setVisible(menu.getVisible());
            node.setEnabled(menu.getEnabled());
            nodeMap.put(menu.getId(), node);
        }
        List<MenuManageItemVO> roots = new ArrayList<MenuManageItemVO>();
        for (SysMenu menu : menus) {
            MenuManageItemVO current = nodeMap.get(menu.getId());
            Long parentId = menu.getParentId();
            if (parentId == null || parentId.longValue() == 0L || !nodeMap.containsKey(parentId)) {
                roots.add(current);
            } else {
                nodeMap.get(parentId).getChildren().add(current);
            }
        }
        sortMenuManageTree(roots, sourceMap);
        return roots;
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        requireRole(roleId);
        return systemManageMapper.findMenuIdsByRoleId(roleId);
    }

    @Override
    public boolean saveRoleMenus(Long roleId, RoleMenuSaveRequest request) {
        requireRole(roleId);
        List<Long> menuIds = normalizeMenuIds(request.getMenuIds());
        validateMenuIds(menuIds);
        systemManageMapper.deleteRoleMenus(roleId);
        for (Long menuId : menuIds) {
            systemManageMapper.insertRoleMenu(roleId, menuId);
        }
        return true;
    }

    @Override
    public Long createMenu(MenuSaveRequest request) {
        validateMenuRequest(request, null);
        SysMenu menu = buildMenuEntity(null, request);
        systemManageMapper.insertMenu(menu);
        return menu.getId();
    }

    @Override
    public boolean updateMenu(Long id, MenuSaveRequest request) {
        validateMenuRequest(request, id);
        SysMenu menu = buildMenuEntity(id, request);
        if (systemManageMapper.updateMenu(menu) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public List<DeptTreeVO> getDeptTree() {
        List<SysDept> departments = deptMapper.findAll();
        Map<Long, DeptTreeVO> nodeMap = new HashMap<Long, DeptTreeVO>();
        for (SysDept department : departments) {
            DeptTreeVO node = new DeptTreeVO();
            node.setId(department.getId());
            node.setParentId(department.getParentId());
            node.setDeptName(department.getDeptName());
            node.setLeader(department.getLeader());
            node.setPhone(department.getPhone());
            node.setSortNo(department.getSortNo());
            node.setEnabled(department.getEnabled());
            node.setCreateTime(department.getCreateTime());
            nodeMap.put(department.getId(), node);
        }
        List<DeptTreeVO> roots = new ArrayList<DeptTreeVO>();
        for (SysDept department : departments) {
            DeptTreeVO current = nodeMap.get(department.getId());
            if (department.getParentId() == null || department.getParentId().longValue() == 0L || !nodeMap.containsKey(department.getParentId())) {
                roots.add(current);
            } else {
                nodeMap.get(department.getParentId()).getChildren().add(current);
            }
        }
        sortDeptTree(roots);
        return roots;
    }

    @Override
    public PageResponse<SysDict> getDictPage(long current, long size, String dictType, String dictLabel, Boolean enabled) {
        long pageSize = normalizePageSize(size);
        long pageNum = normalizePageNum(current);
        long offset = (pageNum - 1) * pageSize;
        List<SysDict> records = dictMapper.findPage(dictType, dictLabel, enabled, offset, pageSize);
        long total = dictMapper.count(dictType, dictLabel, enabled);
        return new PageResponse<SysDict>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createDict(DictSaveRequest request) {
        validateDictRequest(request, null);
        SysDict dict = buildDictEntity(null, request);
        dictMapper.insert(dict);
        return dict.getId();
    }

    @Override
    public boolean updateDict(Long id, DictSaveRequest request) {
        if (dictMapper.findById(id) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        validateDictRequest(request, id);
        SysDict dict = buildDictEntity(id, request);
        if (dictMapper.update(dict) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public PageResponse<UserPageItemVO> getUserPage(long current, long size, String userName, String userPhone, String userEmail, String status) {
        long pageSize = normalizePageSize(size);
        long pageNum = normalizePageNum(current);
        long offset = (pageNum - 1) * pageSize;
        List<UserPageItemRawVO> rawRecords = systemManageMapper.findUserPage(userName, userPhone, userEmail, status, offset, pageSize);
        List<UserPageItemVO> records = new ArrayList<UserPageItemVO>();
        for (UserPageItemRawVO rawRecord : rawRecords) {
            records.add(toUserPageItem(rawRecord));
        }
        long total = systemManageMapper.countUsers(userName, userPhone, userEmail, status);
        return new PageResponse<UserPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public PageResponse<RolePageItemVO> getRolePage(long current, long size, String roleName, String roleCode, Boolean enabled) {
        long pageSize = normalizePageSize(size);
        long pageNum = normalizePageNum(current);
        long offset = (pageNum - 1) * pageSize;
        List<RolePageItemVO> records = systemManageMapper.findRolePage(roleName, roleCode, enabled, offset, pageSize);
        long total = systemManageMapper.countRoles(roleName, roleCode, enabled);
        return new PageResponse<RolePageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public PageResponse<LogPageItemVO> getLogPage(long current, long size, String logType, String userName, String status) {
        long pageSize = normalizePageSize(size);
        long pageNum = normalizePageNum(current);
        long offset = (pageNum - 1) * pageSize;
        List<SysLog> rawRecords = sysLogMapper.findPage(logType, userName, status, offset, pageSize);
        List<LogPageItemVO> records = new ArrayList<LogPageItemVO>();
        for (SysLog rawRecord : rawRecords) {
            records.add(toLogPageItem(rawRecord));
        }
        long total = sysLogMapper.count(logType, userName, status);
        return new PageResponse<LogPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public PageResponse<PostPageItemVO> getPostPage(long current, long size, String postName, String postCode) {
        long pageSize = normalizePageSize(size);
        long pageNum = normalizePageNum(current);
        long offset = (pageNum - 1) * pageSize;
        List<PostPageItemVO> records = systemManageMapper.findPostPage(postName, postCode, offset, pageSize);
        long total = systemManageMapper.countPosts(postName, postCode);
        return new PageResponse<PostPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createUser(UserSaveRequest request) {
        validateUserRequest(request, null);
        SysUser user = new SysUser();
        user.setUsername(request.getUsername().trim());
        user.setPasswordHash(BCrypt.hashpw(DEFAULT_PASSWORD, BCrypt.gensalt()));
        user.setRealName(request.getRealName().trim());
        user.setPhone(trimToNull(request.getPhone()));
        user.setEmail(trimToNull(request.getEmail()));
        user.setDeptId(request.getDeptId());
        user.setPostId(request.getPostId());
        user.setStatus(request.getStatus().trim());
        systemManageMapper.insertUser(user);
        saveUserRoles(user.getId(), request.getRoleCodes());
        return user.getId();
    }

    @Override
    public boolean updateUser(Long id, UserSaveRequest request) {
        SysUser existing = requireUser(id);
        validateUserRequest(request, id);
        existing.setUsername(request.getUsername().trim());
        existing.setRealName(request.getRealName().trim());
        existing.setPhone(trimToNull(request.getPhone()));
        existing.setEmail(trimToNull(request.getEmail()));
        existing.setDeptId(request.getDeptId());
        existing.setPostId(request.getPostId());
        existing.setStatus(request.getStatus().trim());
        systemManageMapper.updateUser(existing);
        saveUserRoles(id, request.getRoleCodes());
        return true;
    }

    @Override
    public boolean toggleUserStatus(Long id) {
        SysUser existing = requireUser(id);
        String status = "ENABLED".equalsIgnoreCase(existing.getStatus()) ? "DISABLED" : "ENABLED";
        systemManageMapper.updateUserStatus(id, status);
        return true;
    }

    @Override
    public Long createRole(RoleSaveRequest request) {
        validateRoleRequest(request, null);
        SysRole role = new SysRole();
        role.setRoleName(request.getRoleName().trim());
        role.setRoleCode(request.getRoleCode().trim());
        role.setSortNo(defaultSortNo(request.getSortNo()));
        role.setEnabled(request.getEnabled());
        role.setRemark(trimToNull(request.getRemark()));
        systemManageMapper.insertRole(role);
        return role.getId();
    }

    @Override
    public boolean updateRole(Long id, RoleSaveRequest request) {
        validateRoleRequest(request, id);
        SysRole role = new SysRole();
        role.setId(id);
        role.setRoleName(request.getRoleName().trim());
        role.setRoleCode(request.getRoleCode().trim());
        role.setSortNo(defaultSortNo(request.getSortNo()));
        role.setEnabled(request.getEnabled());
        role.setRemark(trimToNull(request.getRemark()));
        if (systemManageMapper.updateRole(role) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public Long createDept(DeptSaveRequest request) {
        validateDeptRequest(request, null);
        SysDept dept = new SysDept();
        dept.setParentId(request.getParentId());
        dept.setDeptName(request.getDeptName().trim());
        dept.setLeader(trimToNull(request.getLeader()));
        dept.setPhone(trimToNull(request.getPhone()));
        dept.setSortNo(defaultSortNo(request.getSortNo()));
        dept.setEnabled(request.getEnabled());
        systemManageMapper.insertDept(dept);
        return dept.getId();
    }

    @Override
    public boolean updateDept(Long id, DeptSaveRequest request) {
        validateDeptRequest(request, id);
        SysDept dept = new SysDept();
        dept.setId(id);
        dept.setParentId(request.getParentId());
        dept.setDeptName(request.getDeptName().trim());
        dept.setLeader(trimToNull(request.getLeader()));
        dept.setPhone(trimToNull(request.getPhone()));
        dept.setSortNo(defaultSortNo(request.getSortNo()));
        dept.setEnabled(request.getEnabled());
        if (systemManageMapper.updateDept(dept) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public Long createPost(PostSaveRequest request) {
        validatePostRequest(request, null);
        SysPost post = new SysPost();
        post.setPostName(request.getPostName().trim());
        post.setPostCode(request.getPostCode().trim());
        post.setSortNo(defaultSortNo(request.getSortNo()));
        post.setEnabled(request.getEnabled());
        post.setRemark(trimToNull(request.getRemark()));
        systemManageMapper.insertPost(post);
        return post.getId();
    }

    @Override
    public boolean updatePost(Long id, PostSaveRequest request) {
        validatePostRequest(request, id);
        SysPost post = new SysPost();
        post.setId(id);
        post.setPostName(request.getPostName().trim());
        post.setPostCode(request.getPostCode().trim());
        post.setSortNo(defaultSortNo(request.getSortNo()));
        post.setEnabled(request.getEnabled());
        post.setRemark(trimToNull(request.getRemark()));
        if (systemManageMapper.updatePost(post) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    private void validateUserRequest(UserSaveRequest request, Long id) {
        if (!"ENABLED".equalsIgnoreCase(request.getStatus()) && !"DISABLED".equalsIgnoreCase(request.getStatus())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户状态只支持ENABLED或DISABLED");
        }
        long userCount = id == null ? systemManageMapper.countUserByUsername(request.getUsername().trim()) : systemManageMapper.countUserByUsernameExcludeId(request.getUsername().trim(), id);
        if (userCount > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户名已存在");
        }
        if (systemManageMapper.countDeptById(request.getDeptId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "部门不存在");
        }
        if (systemManageMapper.countPostById(request.getPostId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "岗位不存在");
        }
        validateRoleCodes(request.getRoleCodes());
    }

    private void validateRoleRequest(RoleSaveRequest request, Long id) {
        long roleCount = id == null ? systemManageMapper.countRoleByCode(request.getRoleCode().trim()) : systemManageMapper.countRoleByCodeExcludeId(request.getRoleCode().trim(), id);
        if (roleCount > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "角色编码已存在");
        }
    }

    private void validateDictRequest(DictSaveRequest request, Long id) {
        String dictType = request.getDictType().trim();
        String dictCode = request.getDictCode().trim();
        long count = id == null
            ? dictMapper.countByTypeAndCode(dictType, dictCode)
            : dictMapper.countByTypeAndCodeExcludeId(dictType, dictCode, id);
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "同一dictType下dictCode已存在");
        }
    }

    private void validateDeptRequest(DeptSaveRequest request, Long id) {
        if (request.getParentId() != null && request.getParentId().longValue() != 0L && systemManageMapper.countDeptById(request.getParentId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "父部门不存在");
        }
        if (id != null && id.equals(request.getParentId())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "部门父节点不能是自己");
        }
    }

    private void validatePostRequest(PostSaveRequest request, Long id) {
        long postCount = id == null ? systemManageMapper.countPostByCode(request.getPostCode().trim()) : systemManageMapper.countPostByCodeExcludeId(request.getPostCode().trim(), id);
        if (postCount > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "岗位编码已存在");
        }
    }

    private void validateMenuRequest(MenuSaveRequest request, Long id) {
        String menuType = request.getMenuType().trim().toUpperCase();
        if (!"DIR".equals(menuType) && !"MENU".equals(menuType) && !"BUTTON".equals(menuType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "menuType只支持DIR、MENU、BUTTON");
        }
        long count = id == null ? systemManageMapper.countMenuByName(request.getName().trim()) : systemManageMapper.countMenuByNameExcludeId(request.getName().trim(), id);
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "菜单name已存在");
        }
        if (request.getParentId() != null && request.getParentId().longValue() != 0L && systemManageMapper.countMenuById(request.getParentId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "父菜单不存在");
        }
        if (id != null && id.equals(request.getParentId())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "父菜单不能是自己");
        }
        if ("BUTTON".equals(menuType) && !StringUtils.hasText(request.getPerms())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "按钮类型必须填写perms");
        }
    }

    private void validateRoleCodes(List<String> roleCodes) {
        List<String> normalized = normalizeRoleCodes(roleCodes);
        List<Long> roleIds = systemManageMapper.findRoleIdsByCodes(normalized);
        if (roleIds.size() != normalized.size()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "角色编码不存在或包含重复值");
        }
    }

    private void saveUserRoles(Long userId, List<String> roleCodes) {
        List<String> normalized = normalizeRoleCodes(roleCodes);
        List<Long> roleIds = systemManageMapper.findRoleIdsByCodes(normalized);
        if (roleIds.size() != normalized.size()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "角色编码不存在或包含重复值");
        }
        systemManageMapper.deleteUserRoles(userId);
        for (Long roleId : roleIds) {
            systemManageMapper.insertUserRole(userId, roleId);
        }
    }

    private List<String> normalizeRoleCodes(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "roleCodes不能为空");
        }
        Set<String> unique = new LinkedHashSet<String>();
        for (String roleCode : roleCodes) {
            String value = trimToNull(roleCode);
            if (!StringUtils.hasText(value)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "roleCodes包含空值");
            }
            unique.add(value);
        }
        return new ArrayList<String>(unique);
    }

    private List<Long> normalizeMenuIds(List<Long> menuIds) {
        if (menuIds == null) {
            return new ArrayList<Long>();
        }
        return new ArrayList<Long>(new LinkedHashSet<Long>(menuIds));
    }

    private void validateMenuIds(List<Long> menuIds) {
        for (Long menuId : menuIds) {
            if (menuId == null || systemManageMapper.countMenuById(menuId) == 0) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "菜单ID不存在: " + menuId);
            }
        }
    }

    private SysUser requireUser(Long id) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return user;
    }

    private void requireRole(Long roleId) {
        if (systemManageMapper.countRoleById(roleId) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
    }

    private SysDict buildDictEntity(Long id, DictSaveRequest request) {
        SysDict dict = new SysDict();
        dict.setId(id);
        dict.setDictType(request.getDictType().trim());
        dict.setDictCode(request.getDictCode().trim());
        dict.setDictLabel(request.getDictLabel().trim());
        dict.setSortNo(defaultSortNo(request.getSortNo()));
        dict.setEnabled(request.getEnabled());
        dict.setRemark(trimToNull(request.getRemark()));
        return dict;
    }

    private SysMenu buildMenuEntity(Long id, MenuSaveRequest request) {
        SysMenu menu = new SysMenu();
        menu.setId(id);
        menu.setParentId(request.getParentId());
        menu.setMenuType(request.getMenuType().trim().toUpperCase());
        menu.setTitle(request.getTitle().trim());
        menu.setName(request.getName().trim());
        menu.setPath(trimToNull(request.getPath()));
        menu.setComponent(trimToNull(request.getComponent()));
        menu.setIcon(trimToNull(request.getIcon()));
        menu.setPerms(trimToNull(request.getPerms()));
        menu.setSortNo(defaultSortNo(request.getSortNo()));
        menu.setVisible(request.getVisible());
        menu.setEnabled(request.getEnabled());
        return menu;
    }

    private long normalizePageNum(long current) {
        return current <= 0 ? 1 : current;
    }

    private long normalizePageSize(long size) {
        return size <= 0 ? 20 : size;
    }

    private void deduplicateAuthList(Map<Long, MenuTreeVO> nodeMap) {
        for (MenuTreeVO node : nodeMap.values()) {
            List<MenuAuthVO> authList = node.getMeta().getAuthList();
            Map<String, MenuAuthVO> unique = new HashMap<String, MenuAuthVO>();
            List<MenuAuthVO> deduplicated = new ArrayList<MenuAuthVO>();
            for (MenuAuthVO auth : authList) {
                if (auth == null || !StringUtils.hasText(auth.getAuthMark()) || unique.containsKey(auth.getAuthMark())) {
                    continue;
                }
                unique.put(auth.getAuthMark(), auth);
                deduplicated.add(auth);
            }
            node.getMeta().setAuthList(deduplicated);
        }
    }

    private void sortMenuTree(List<MenuTreeVO> menus, final Map<Long, SysMenu> sourceMap) {
        menus.sort(new Comparator<MenuTreeVO>() {
            @Override
            public int compare(MenuTreeVO left, MenuTreeVO right) {
                int sortCompare = Integer.compare(resolveMenuSortNo(left.getId(), sourceMap), resolveMenuSortNo(right.getId(), sourceMap));
                if (sortCompare != 0) {
                    return sortCompare;
                }
                return left.getId().compareTo(right.getId());
            }
        });
        for (MenuTreeVO menu : menus) {
            if (!menu.getChildren().isEmpty()) {
                sortMenuTree(menu.getChildren(), sourceMap);
            }
        }
    }

    private void sortMenuManageTree(List<MenuManageItemVO> menus, final Map<Long, SysMenu> sourceMap) {
        menus.sort(new Comparator<MenuManageItemVO>() {
            @Override
            public int compare(MenuManageItemVO left, MenuManageItemVO right) {
                int sortCompare = Integer.compare(resolveMenuSortNo(left.getId(), sourceMap), resolveMenuSortNo(right.getId(), sourceMap));
                if (sortCompare != 0) {
                    return sortCompare;
                }
                return left.getId().compareTo(right.getId());
            }
        });
        for (MenuManageItemVO menu : menus) {
            if (!menu.getChildren().isEmpty()) {
                sortMenuManageTree(menu.getChildren(), sourceMap);
            }
        }
    }

    private void sortDeptTree(List<DeptTreeVO> departments) {
        departments.sort(new Comparator<DeptTreeVO>() {
            @Override
            public int compare(DeptTreeVO left, DeptTreeVO right) {
                Integer leftSort = left.getSortNo() == null ? Integer.MAX_VALUE : left.getSortNo();
                Integer rightSort = right.getSortNo() == null ? Integer.MAX_VALUE : right.getSortNo();
                int sortCompare = leftSort.compareTo(rightSort);
                if (sortCompare != 0) {
                    return sortCompare;
                }
                return left.getId().compareTo(right.getId());
            }
        });
        for (DeptTreeVO department : departments) {
            if (!department.getChildren().isEmpty()) {
                sortDeptTree(department.getChildren());
            }
        }
    }

    private int resolveMenuSortNo(Long id, Map<Long, SysMenu> sourceMap) {
        SysMenu menu = sourceMap.get(id);
        return menu == null || menu.getSortNo() == null ? Integer.MAX_VALUE : menu.getSortNo();
    }

    private UserPageItemVO toUserPageItem(UserPageItemRawVO raw) {
        UserPageItemVO item = new UserPageItemVO();
        item.setId(raw.getId());
        item.setUsername(raw.getUsername());
        item.setRealName(raw.getRealName());
        item.setPhone(raw.getPhone());
        item.setEmail(raw.getEmail());
        item.setDeptId(raw.getDeptId());
        item.setDeptName(raw.getDeptName());
        item.setPostId(raw.getPostId());
        item.setPostName(raw.getPostName());
        item.setAvatar(raw.getAvatar());
        item.setStatus(raw.getStatus());
        item.setRoleCodes(splitRoleCodes(raw.getRoleCodesText()));
        item.setCreateTime(raw.getCreateTime());
        item.setLastLoginTime(raw.getLastLoginTime());
        return item;
    }

    private List<String> splitRoleCodes(String roleCodesText) {
        if (!StringUtils.hasText(roleCodesText)) {
            return new ArrayList<String>();
        }
        List<String> roleCodes = new ArrayList<String>();
        for (String roleCode : Arrays.asList(roleCodesText.split(","))) {
            String trimmed = roleCode == null ? null : roleCode.trim();
            if (StringUtils.hasText(trimmed) && !roleCodes.contains(trimmed)) {
                roleCodes.add(trimmed);
            }
        }
        return roleCodes;
    }

    private LogPageItemVO toLogPageItem(SysLog log) {
        LogPageItemVO item = new LogPageItemVO();
        item.setId(log.getId());
        item.setLogType(log.getLogType());
        item.setTitle(log.getAction());
        item.setUserName(log.getUsername());
        item.setIp(log.getIp());
        item.setStatus(Boolean.TRUE.equals(log.getSuccess()) ? "SUCCESS" : "FAIL");
        item.setDetail(log.getMessage());
        item.setCreateTime(log.getCreateTime());
        return item;
    }

    private Integer defaultSortNo(Integer sortNo) {
        return sortNo == null ? 0 : sortNo;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}

