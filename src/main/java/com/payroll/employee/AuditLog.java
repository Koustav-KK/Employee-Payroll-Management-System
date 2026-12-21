package com.payroll.employee;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "audit_log",
        indexes = @Index(name = "ix_audit_log_created_at", columnList = "createdAt"))
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false, length = 100)
    private String actor;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 40)
    private AuditAction action;

    @Column(length = 30)
    private String targetType;

    @Column(length = 30)
    private String targetId;

    @Column(length = 64)
    private String ipAddress;

    @Nationalized
    @Column(length = 500)
    private String details;

    protected AuditLog() {
    }

    public AuditLog(String actor, AuditAction action, String targetType,
                    String targetId, String details, String ipAddress) {
        this.createdAt = Instant.now();
        this.actor = actor;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.details = details;
        this.ipAddress = ipAddress;
    }

    public Long getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getActor() { return actor; }
    public AuditAction getAction() { return action; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getDetails() { return details; }
    public String getIpAddress() { return ipAddress; }
}