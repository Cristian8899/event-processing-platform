package com.crist.platform.authservice.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(
            String action,
            UUID actorId,
            String actorEmail,
            String actorRole,
            String service,
            String resource,
            String status,
            String details
    ) {
        AuditLog auditLog = AuditLog.builder()
                .action(action)
                .actorId(actorId)
                .actorEmail(actorEmail)
                .actorRole(actorRole)
                .service(service)
                .resource(resource)
                .status(status)
                .details(details)
                .build();

        auditLogRepository.save(auditLog);
    }
}