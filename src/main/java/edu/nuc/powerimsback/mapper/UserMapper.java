package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.SysUser;
import edu.nuc.powerimsback.vo.UserInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {

    SysUser findByUsername(@Param("username") String username);

    SysUser findById(@Param("id") Long id);

    SysUser findByRealName(@Param("realName") String realName);

    UserInfoVO findUserInfoById(@Param("userId") Long userId);

    List<String> findRoleCodesByUserId(@Param("userId") Long userId);

    int updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);
}
