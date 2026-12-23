package com.payroll.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Modifying
    @Transactional
    @Query("delete from AuditLog a where a.action = :action and a.createdAt < :before")
    int deleteOlderThan(@Param("action") AuditAction action, @Param("before") Instant before);
}