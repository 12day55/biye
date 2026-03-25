package edu.nuc.powerimsback.service.impl;

import edu.nuc.powerimsback.entity.SysLog;
import edu.nuc.powerimsback.entity.SysUser;
import edu.nuc.powerimsback.mapper.SysLogMapper;
import edu.nuc.powerimsback.mapper.UserMapper;
import edu.nuc.powerimsback.service.AuditLogService;
import edu.nuc.powerimsback.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final SysLogMapper sysLogMapper;
    private final UserMapper userMapper;

    public AuditLogServiceImpl(SysLogMapper sysLogMapper, UserMapper userMapper) {
        this.sysLogMapper = sysLogMapper;
        this.userMapper = userMapper;
    }

    @Override
    public void recordLogin(String username, String realName, String status, String message) {
        SysLog log = new SysLog();
        log.setLogType("LOGIN");
        log.setUsername(realName != null ? realName : username);
        log.setAction("用户登录");
        log.setSuccess("SUCCESS".equalsIgnoreCase(status));
        log.setMessage(message);
        log.setCreateTime(LocalDateTime.now());
        SysUser user = userMapper.findByUsername(username);
        if (user != null) {
            log.setUserId(user.getId());
            log.setUsername(user.getRealName());
        }
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.setUri(request.getRequestURI());
            log.setIp(request.getRemoteAddr());
        }
        sysLogMapper.insert(log);
    }

    @Override
    public void recordOperation(String moduleName, String businessType, String methodName, String requestUri, String status, String errorMessage) {
        SysLog log = new SysLog();
        log.setLogType("OP");
        log.setAction(moduleName + "-" + businessType);
        log.setUri(requestUri);
        log.setSuccess("SUCCESS".equalsIgnoreCase(status));
        log.setMessage(errorMessage);
        log.setCreateTime(LocalDateTime.now());
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.setIp(request.getRemoteAddr());
        }
        Long userId = SecurityUtils.getLoginUserIdOrNull();
        log.setUserId(userId);
        if (userId != null) {
            SysUser user = userMapper.findById(userId);
            if (user != null) {
                log.setUsername(user.getRealName());
            }
        }
        sysLogMapper.insert(log);
    }
}