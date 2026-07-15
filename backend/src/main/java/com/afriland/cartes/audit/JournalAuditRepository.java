package com.afriland.cartes.audit;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, UUID>, JpaSpecificationExecutor<JournalAudit> {
}
