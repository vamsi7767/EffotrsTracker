package com.service;

 

public interface AuditLogService {

    void saveLog(String username,
                 String module,
                 String action);

}
