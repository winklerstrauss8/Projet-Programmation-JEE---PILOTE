package iai.pilote.repositories;

import iai.pilote.models.JournalAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {
    Page<JournalAudit> findByTypeObjet(String typeObjet, Pageable pageable);
}
