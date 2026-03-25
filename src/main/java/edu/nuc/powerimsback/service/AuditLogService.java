package edu.nuc.powerimsback.service;

public interface AuditLogService {

    void recordLogin(String username, String realName, String status, String message);

    void recordOperation(String moduleName, String businessType, String methodName, String requestUri, String status, String errorMessage);
}
