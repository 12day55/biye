package edu.nuc.powerimsback.support.aspect;

import edu.nuc.powerimsback.service.AuditLogService;
import edu.nuc.powerimsback.support.annotation.AuditLog;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuditLogAspect {

    private final AuditLogService auditLogService;

    public AuditLogAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getDeclaringTypeName() + "." + signature.getName();
        String requestUri = "/";
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            requestUri = request.getRequestURI();
        }
        try {
            Object result = joinPoint.proceed();
            auditLogService.recordOperation(auditLog.module(), auditLog.businessType(), methodName, requestUri, "SUCCESS", null);
            return result;
        } catch (Throwable throwable) {
            auditLogService.recordOperation(auditLog.module(), auditLog.businessType(), methodName, requestUri, "FAIL", throwable.getMessage());
            throw throwable;
        }
    }
}
