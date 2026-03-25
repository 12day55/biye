package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.SysDept;
import edu.nuc.powerimsback.entity.SysMenu;
import edu.nuc.powerimsback.entity.SysPost;
import edu.nuc.powerimsback.entity.SysRole;
import edu.nuc.powerimsback.entity.SysUser;
import edu.nuc.powerimsback.vo.PostPageItemVO;
import edu.nuc.powerimsback.vo.RolePageItemVO;
import edu.nuc.powerimsback.vo.UserPageItemRawVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SystemManageMapper {

    List<UserPageItemRawVO> findUserPage(@Param("userName") String userName,
                                         @Param("userPhone") String userPhone,
                                         @Param("userEmail") String userEmail,
                                         @Param("status") String status,
                                         @Param("offset") long offset,
                                         @Param("size") long size);
    long countUsers(@Param("userName") String userName,
                    @Param("userPhone") String userPhone,
                    @Param("userEmail") String userEmail,
                    @Param("status") String status);
    long countUserByUsername(@Param("username") String username);
    long countUserByUsernameExcludeId(@Param("username") String username, @Param("id") Long id);
    int insertUser(SysUser user);
    int updateUser(SysUser user);
    int updateUserStatus(@Param("id") Long id, @Param("status") String status);
    int deleteUserRoles(@Param("userId") Long userId);
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
    List<Long> findRoleIdsByCodes(@Param("roleCodes") List<String> roleCodes);
    long countDeptById(@Param("id") Long id);
    int insertDept(SysDept dept);
    int updateDept(SysDept dept);
    List<RolePageItemVO> findRolePage(@Param("roleName") String roleName,
                                      @Param("roleCode") String roleCode,
                                      @Param("enabled") Boolean enabled,
                                      @Param("offset") long offset,
                                      @Param("size") long size);
    long countRoles(@Param("roleName") String roleName,
                    @Param("roleCode") String roleCode,
                    @Param("enabled") Boolean enabled);
    long countRoleByCode(@Param("roleCode") String roleCode);
    long countRoleByCodeExcludeId(@Param("roleCode") String roleCode, @Param("id") Long id);
    long countRoleById(@Param("id") Long id);
    int insertRole(SysRole role);
    int updateRole(SysRole role);
    List<PostPageItemVO> findPostPage(@Param("postName") String postName,
                                      @Param("postCode") String postCode,
                                      @Param("offset") long offset,
                                      @Param("size") long size);
    long countPosts(@Param("postName") String postName,
                    @Param("postCode") String postCode);
    long countPostById(@Param("id") Long id);
    long countPostByCode(@Param("postCode") String postCode);
    long countPostByCodeExcludeId(@Param("postCode") String postCode, @Param("id") Long id);
    int insertPost(SysPost post);
    int updatePost(SysPost post);
    long countMenuById(@Param("id") Long id);
    long countMenuByName(@Param("name") String name);
    long countMenuByNameExcludeId(@Param("name") String name, @Param("id") Long id);
    List<SysMenu> findAllMenus();
    int insertMenu(SysMenu menu);
    int updateMenu(SysMenu menu);
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
    int deleteRoleMenus(@Param("roleId") Long roleId);
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}