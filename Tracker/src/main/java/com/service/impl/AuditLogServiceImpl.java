package com.service.impl;

 

import org.springframework.stereotype.Service;

import com.entity.AuditLog;
import com.repository.AuditLogRepository;
import com.service.AuditLogService;

 
@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogServiceImpl(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveLog(String username,
                        String module,
                        String action) {

        AuditLog log = new AuditLog();

        log.setUsername(username);
        log.setModule(module);
        log.setAction(action);

        repository.save(log);

    }

}
