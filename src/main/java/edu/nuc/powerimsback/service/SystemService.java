package edu.nuc.powerimsback.service;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.DeptSaveRequest;
import edu.nuc.powerimsback.dto.DictSaveRequest;
import edu.nuc.powerimsback.dto.MenuSaveRequest;
import edu.nuc.powerimsback.dto.PostSaveRequest;
import edu.nuc.powerimsback.dto.RoleMenuSaveRequest;
import edu.nuc.powerimsback.dto.RoleSaveRequest;
import edu.nuc.powerimsback.dto.UserSaveRequest;
import edu.nuc.powerimsback.entity.SysDict;
import edu.nuc.powerimsback.vo.DeptTreeVO;
import edu.nuc.powerimsback.vo.LogPageItemVO;
import edu.nuc.powerimsback.vo.MenuManageItemVO;
import edu.nuc.powerimsback.vo.MenuTreeVO;
import edu.nuc.powerimsback.vo.PostPageItemVO;
import edu.nuc.powerimsback.vo.RolePageItemVO;
import edu.nuc.powerimsback.vo.UserPageItemVO;

import java.util.List;

public interface SystemService {

    List<MenuTreeVO> getCurrentUserMenus();

    List<DeptTreeVO> getDeptTree();

    PageResponse<SysDict> getDictPage(long current, long size, String dictType, String dictLabel, Boolean enabled);

    Long createDict(DictSaveRequest request);

    boolean updateDict(Long id, DictSaveRequest request);

    PageResponse<UserPageItemVO> getUserPage(long current, long size, String userName, String userPhone, String userEmail, String status);

    PageResponse<RolePageItemVO> getRolePage(long current, long size, String roleName, String roleCode, Boolean enabled);

    PageResponse<LogPageItemVO> getLogPage(long current, long size, String logType, String userName, String status);

    PageResponse<PostPageItemVO> getPostPage(long current, long size, String postName, String postCode);

    List<MenuManageItemVO> getMenuManageTree();

    List<Long> getRoleMenuIds(Long roleId);

    boolean saveRoleMenus(Long roleId, RoleMenuSaveRequest request);

    Long createMenu(MenuSaveRequest request);

    boolean updateMenu(Long id, MenuSaveRequest request);

    Long createUser(UserSaveRequest request);

    boolean updateUser(Long id, UserSaveRequest request);

    boolean toggleUserStatus(Long id);

    Long createRole(RoleSaveRequest request);

    boolean updateRole(Long id, RoleSaveRequest request);

    Long createDept(DeptSaveRequest request);

    boolean updateDept(Long id, DeptSaveRequest request);

    Long createPost(PostSaveRequest request);

    boolean updatePost(Long id, PostSaveRequest request);
}