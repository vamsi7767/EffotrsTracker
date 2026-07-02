package com.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long>{

}
