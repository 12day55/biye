package edu.nuc.powerimsback.config;

import cn.dev33.satoken.stp.StpInterface;
import edu.nuc.powerimsback.mapper.MenuMapper;
import edu.nuc.powerimsback.mapper.UserMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {

    private final UserMapper userMapper;
    private final MenuMapper menuMapper;

    public StpInterfaceImpl(UserMapper userMapper, MenuMapper menuMapper) {
        this.userMapper = userMapper;
        this.menuMapper = menuMapper;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = parseUserId(loginId);
        return userId == null ? new ArrayList<String>() : menuMapper.findPermissionCodesByUserId(userId);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = parseUserId(loginId);
        return userId == null ? new ArrayList<String>() : userMapper.findRoleCodesByUserId(userId);
    }

    private Long parseUserId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(loginId));
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
