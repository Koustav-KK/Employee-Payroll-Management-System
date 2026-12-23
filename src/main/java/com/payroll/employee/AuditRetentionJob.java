package com.payroll.employee;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class AuditRetentionJob {

    private static final Logger logger = LoggerFactory.getLogger(AuditRetentionJob.class);

    private final AuditLogRepository auditLogRepository;
    private final int loginSuccessDays;
    private final int loginFailedDays;

    public AuditRetentionJob(
            AuditLogRepository auditLogRepository,
            @Value("${app.audit.retention.login-success-days:90}") int loginSuccessDays,
            @Value("${app.audit.retention.login-failed-days:365}") int loginFailedDays) {
        this.auditLogRepository = auditLogRepository;
        this.loginSuccessDays = loginSuccessDays;
        this.loginFailedDays = loginFailedDays;
    }
    // 1 minute after startup, then every 24 hours while the app is awake
    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "PT24H")
    public void cleanUp() {
        try {
            Instant now = Instant.now();
            int signIns = auditLogRepository.deleteOlderThan(
                    AuditAction.LOGIN_SUCCESS, now.minus(Duration.ofDays(loginSuccessDays)));
            int failed = auditLogRepository.deleteOlderThan(
                    AuditAction.LOGIN_FAILED, now.minus(Duration.ofDays(loginFailedDays)));

            logger.info("Audit retention: deleted {} sign-in and {} failed sign-in rows", signIns, failed);
        } catch (Exception e) {
            logger.warn("Audit retention failed: {}", e.getMessage());
        }
    }
}