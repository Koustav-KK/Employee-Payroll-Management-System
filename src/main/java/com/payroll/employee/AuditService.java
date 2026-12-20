package com.payroll.employee;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {

    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository auditLogRepository;
    private final TransactionTemplate newTransaction;

    public AuditService(AuditLogRepository auditLogRepository,
                        PlatformTransactionManager transactionManager) {
        this.auditLogRepository = auditLogRepository;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public void record(AuditAction action, String targetType, Object targetId, String details) {
        save(currentUsername(), action, targetType, targetId, details);
    }

    public void recordAs(String actor, AuditAction action, String details) {
        save(actor, action, null, null, details);
    }

    private void save(String actor, AuditAction action, String targetType,
                      Object targetId, String details) {
        try {
            AuditLog entry = new AuditLog(
                    trim(actor == null || actor.isBlank() ? "(unknown)" : actor, 100),
                    action,
                    targetType,
                    targetId == null ? null : trim(String.valueOf(targetId), 30),
                    trim(details, 500),
                    trim(clientIp(), 64));
            newTransaction.executeWithoutResult(status -> auditLogRepository.save(entry));
        } catch (Exception e) {
            logger.warn("Could not write audit log for {}: {}", action, e.getMessage());
        }
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? "system" : auth.getName();
    }

    private String clientIp() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static String trim(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }
}