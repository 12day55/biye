package edu.nuc.powerimsback.service.impl;

import cn.dev33.satoken.secure.SaSecureUtil;
import cn.dev33.satoken.stp.StpUtil;
import edu.nuc.powerimsback.dto.LoginRequest;
import edu.nuc.powerimsback.entity.SysUser;
import edu.nuc.powerimsback.enums.ErrorCode;
import edu.nuc.powerimsback.exception.BusinessException;
import edu.nuc.powerimsback.mapper.MenuMapper;
import edu.nuc.powerimsback.mapper.UserMapper;
import edu.nuc.powerimsback.properties.AuthProperties;
import edu.nuc.powerimsback.service.AuditLogService;
import edu.nuc.powerimsback.service.AuthService;
import edu.nuc.powerimsback.util.SecurityUtils;
import edu.nuc.powerimsback.vo.LoginResponse;
import edu.nuc.powerimsback.vo.UserInfoVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final MenuMapper menuMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final AuthProperties authProperties;
    private final AuditLogService auditLogService;

    public AuthServiceImpl(UserMapper userMapper,
                           MenuMapper menuMapper,
                           StringRedisTemplate stringRedisTemplate,
                           AuthProperties authProperties,
                           AuditLogService auditLogService) {
        this.userMapper = userMapper;
        this.menuMapper = menuMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.authProperties = authProperties;
        this.auditLogService = auditLogService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        SysUser user = userMapper.findByUsername(request.getUserName());
        if (user == null) {
            auditLogService.recordLogin(request.getUserName(), null, "FAIL", ErrorCode.LOGIN_FAILED.getMessage());
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        if (!matchesPassword(request.getPassword(), user.getPasswordHash())) {
            auditLogService.recordLogin(request.getUserName(), user.getRealName(), "FAIL", ErrorCode.LOGIN_FAILED.getMessage());
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        if (!"ENABLED".equalsIgnoreCase(user.getStatus())) {
            auditLogService.recordLogin(request.getUserName(), user.getRealName(), "FAIL", ErrorCode.USER_DISABLED.getMessage());
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }
        StpUtil.login(user.getId());
        String token = "Bearer " + StpUtil.getTokenValue();
        String refreshToken = "refresh_" + UUID.randomUUID().toString().replace("-", "");
        stringRedisTemplate.opsForValue().set(buildRefreshTokenKey(refreshToken), String.valueOf(user.getId()), Duration.ofSeconds(authProperties.getRefreshTokenTimeoutSeconds()));
        userMapper.updateLastLoginTime(user.getId(), LocalDateTime.now());
        auditLogService.recordLogin(user.getUsername(), user.getRealName(), "SUCCESS", "登录成功");
        return new LoginResponse(token, refreshToken, StpUtil.getTokenTimeout());
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        Long userId = SecurityUtils.getLoginUserId();
        UserInfoVO userInfoVO = userMapper.findUserInfoById(userId);
        if (userInfoVO == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        List<String> roles = userMapper.findRoleCodesByUserId(userId);
        List<String> buttons = menuMapper.findButtonPermissionsByUserId(userId);
        userInfoVO.setRoles(roles);
        userInfoVO.setButtons(buttons);
        return userInfoVO;
    }

    private boolean matchesPassword(String rawPassword, String storedPasswordHash) {
        if (!StringUtils.hasText(storedPasswordHash)) {
            return false;
        }
        if (storedPasswordHash.startsWith("$2a$") || storedPasswordHash.startsWith("$2b$") || storedPasswordHash.startsWith("$2y$")) {
            return BCrypt.checkpw(rawPassword, storedPasswordHash);
        }
        return SaSecureUtil.sha256(rawPassword).equalsIgnoreCase(storedPasswordHash);
    }

    private String buildRefreshTokenKey(String refreshToken) {
        return authProperties.getRefreshTokenPrefix() + refreshToken;
    }
}
